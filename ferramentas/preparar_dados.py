"""
Gera os arquivos CSV usados pelo Dream Setup a partir do dataset público
docyx/pc-part-dataset (licença MIT, dados coletados do PCPartPicker, preços em USD).

Uso:
    git clone --depth 1 https://github.com/docyx/pc-part-dataset.git
    python3 preparar_dados.py pc-part-dataset/data/csv ../dados

O dataset original não tem todos os campos de compatibilidade, então este script:
  - deriva o SOQUETE do processador a partir da microarquitetura;
  - deriva o TIPO DE MEMÓRIA (DDR4/DDR5) da placa-mãe a partir do soquete/nome;
  - acrescenta o CONSUMO (W) das placas de vídeo a partir das especificações oficiais;
  - mantém só plataformas atuais (AM4, AM5, LGA1700, LGA1851) e peças com preço.
"""
import csv
import re
import sys
from pathlib import Path

ORIGEM = Path(sys.argv[1])
DESTINO = Path(sys.argv[2])
DESTINO.mkdir(parents=True, exist_ok=True)

# Microarquitetura -> soquete (apenas linhas desktop Ryzen / Core)
SOQUETE_POR_ARQUITETURA = {
    "Zen 2": "AM4", "Zen 3": "AM4",
    "Zen 4": "AM5", "Zen 5": "AM5",
    "Alder Lake": "LGA1700", "Raptor Lake": "LGA1700", "Raptor Lake Refresh": "LGA1700",
    "Arrow Lake": "LGA1851",
}

# Consumo oficial (W) - NVIDIA (Total Graphics Power) / AMD (Total Board Power)
CONSUMO_GPU = {
    "GeForce RTX 4060": 115, "GeForce RTX 4060 Ti": 160, "GeForce RTX 4060 Ti 16GB": 160,
    "GeForce RTX 4070": 200, "GeForce RTX 4070 SUPER": 220, "GeForce RTX 4070 Ti": 285,
    "GeForce RTX 4070 Ti SUPER": 285, "GeForce RTX 4080": 320, "GeForce RTX 4080 SUPER": 320,
    "GeForce RTX 4090": 450,
    "GeForce RTX 5050": 130, "GeForce RTX 5060": 145, "GeForce RTX 5060 Ti": 180,
    "GeForce RTX 5070": 250, "GeForce RTX 5070 Ti": 300, "GeForce RTX 5080": 360,
    "GeForce RTX 5090": 575,
    "Radeon RX 7600": 165, "Radeon RX 7600 XT": 190, "Radeon RX 7700 XT": 245,
    "Radeon RX 7800 XT": 263, "Radeon RX 7900 GRE": 260, "Radeon RX 7900 XT": 315,
    "Radeon RX 7900 XTX": 355,
    "Radeon RX 9060 XT": 160, "Radeon RX 9070": 220, "Radeon RX 9070 XT": 304,
}

FORMATO_PLACA = {"ATX": "ATX", "Micro ATX": "MicroATX", "Mini ITX": "MiniITX"}


def ler(nome):
    with open(ORIGEM / f"{nome}.csv", encoding="utf-8") as f:
        return [l for l in csv.DictReader(f) if l["price"]]


def limpar(texto):
    # ';' é o separador dos nossos arquivos
    return texto.replace(";", ",").strip()


def gravar(nome, cabecalho, linhas, prefixo):
    with open(DESTINO / f"{nome}.csv", "w", encoding="utf-8", newline="") as f:
        f.write(";".join(["id"] + cabecalho) + "\n")
        for i, linha in enumerate(linhas, 1):
            campos = [f"{prefixo}{i:04d}"] + [limpar(str(c)) for c in linha]
            f.write(";".join(campos) + "\n")
    print(f"{nome}.csv: {len(linhas)} peças")


# ---------- Processadores ----------
cpus = []
for c in ler("cpu"):
    soquete = SOQUETE_POR_ARQUITETURA.get(c["microarchitecture"])
    if not soquete or "Threadripper" in c["name"] or "EPYC" in c["name"]:
        continue
    integrado = "sim" if c["graphics"] else "nao"
    cpus.append([c["name"], c["price"], c["core_count"], c["core_clock"],
                 c["boost_clock"] or c["core_clock"], soquete, c["tdp"], integrado])
gravar("processadores",
       ["nome", "preco", "nucleos", "clockBase", "clockBoost", "soquete", "tdp", "videoIntegrado"],
       cpus, "CPU")


# ---------- Placas-mãe ----------
def tipo_memoria(socket, nome):
    if socket in ("AM5", "LGA1851"):
        return "DDR5"
    if socket == "AM4":
        return "DDR4"
    # LGA1700 aceita DDR4 ou DDR5, depende do modelo. Os fabricantes marcam as
    # versões DDR4 no nome ("DDR4", "D4"); Asus/MSI/Gigabyte sem marca = DDR5.
    if re.search(r"DDR4|\bD4\b|/D4", nome):
        return "DDR4"
    if re.search(r"DDR5|\bD5\b", nome) or nome.split()[0] in ("Asus", "MSI", "Gigabyte"):
        return "DDR5"
    return None  # modelo ambíguo: fica de fora


placas = []
for p in ler("motherboard"):
    if p["socket"] not in ("AM4", "AM5", "LGA1700", "LGA1851"):
        continue
    formato = FORMATO_PLACA.get(p["form_factor"])
    memoria = tipo_memoria(p["socket"], p["name"])
    if not formato or not memoria or not p["max_memory"] or not p["memory_slots"]:
        continue
    placas.append([p["name"], p["price"], p["socket"], formato, memoria,
                   p["max_memory"], p["memory_slots"]])
gravar("placas_mae",
       ["nome", "preco", "soquete", "formato", "tipoMemoria", "memoriaMaxGB", "slotsMemoria"],
       placas, "MB")

# ---------- Memórias RAM ----------
memorias = []
for m in ler("memory"):
    geracao, velocidade = m["speed"].split(",")
    modulos, gb = m["modules"].split(",")
    if geracao not in ("4", "5"):
        continue
    memorias.append([m["name"], m["price"], f"DDR{geracao}", velocidade, modulos, gb,
                     m["cas_latency"] or "0"])
gravar("memorias",
       ["nome", "preco", "tipo", "velocidadeMHz", "modulos", "gbPorModulo", "latenciaCas"],
       memorias, "RAM")

# ---------- Placas de vídeo ----------
gpus = []
for g in ler("video-card"):
    consumo = CONSUMO_GPU.get(g["chipset"])
    if not consumo:
        continue
    gpus.append([f'{g["name"]} ({g["chipset"]})', g["price"], g["chipset"],
                 g["memory"] or "0", consumo])
gravar("placas_video", ["nome", "preco", "chipset", "memoriaGB", "consumoW"], gpus, "GPU")

# ---------- Fontes ----------
fontes = []
for f in ler("power-supply"):
    if f["type"] != "ATX" or not f["wattage"]:
        continue
    eficiencia = {"": "sem selo 80 Plus", "plus": "80 Plus"}.get(
        f["efficiency"], "80 Plus " + f["efficiency"].capitalize())
    modular = {"Full": "total", "Full / Side": "total", "Semi": "semi"}.get(f["modular"], "nao")
    fontes.append([f["name"], f["price"], f["wattage"], eficiencia, modular])
gravar("fontes", ["nome", "preco", "potenciaW", "eficiencia", "modular"], fontes, "PSU")

# ---------- Gabinetes ----------
gabinetes = []
for g in ler("case"):
    tipo = g["type"]
    if "Test Bench" in tipo or tipo == "HTPC" or g["psu"]:
        continue
    if tipo.startswith("ATX"):
        maior = "ATX"
    elif tipo.startswith("MicroATX"):
        maior = "MicroATX"
    elif tipo.startswith("Mini ITX"):
        maior = "MiniITX"
    else:
        continue
    gabinetes.append([g["name"], g["price"], tipo, maior, g["internal_35_bays"] or "0"])
gravar("gabinetes", ["nome", "preco", "tipo", "maiorPlacaSuportada", "baias35"], gabinetes, "CASE")

# ---------- Armazenamento ----------
discos = []
for d in ler("internal-hard-drive"):
    interface = d["interface"]
    if not (interface == "SATA 6.0 Gb/s" or re.fullmatch(r"M\.2 PCIe [345]\.0 X4", interface)):
        continue
    if d["form_factor"] not in ("2.5", "3.5", "M.2-2280"):
        continue
    tipo = "SSD" if d["type"] == "SSD" else "HDD"
    discos.append([d["name"], d["price"], d["capacity"], tipo, d["form_factor"], interface])
gravar("armazenamentos", ["nome", "preco", "capacidadeGB", "tipo", "formato", "interface"],
       discos, "DSK")
