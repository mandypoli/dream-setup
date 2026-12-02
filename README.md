# ✦ Dream Setup

Assistente de terminal em Java para montar um computador **só com peças que funcionam juntas**.

O usuário escolhe as peças na ordem que quiser. A cada escolha, as listas mostram apenas o que é compatível com a montagem atual. Se alguém tentar instalar uma peça incompatível, o sistema recusa e explica o motivo.

> Trabalho final da disciplina **Programação Orientada a Objetos 1**.

---

## Demonstração

```text
Placa-mãe: Asus PRIME B650-PLUS WIFI | AM5 | ATX | DDR5

Categoria: Processador
  CPU0001   AMD Ryzen 7 9800X3D   US$ 451,50 | AM5 | 8 núcleos | 4.7-5.2 GHz | 120 W
  CPU0003   AMD Ryzen 5 7600X     US$ 170,49 | AM5 | 6 núcleos | 4.7-5.3 GHz | 105 W
  ...
  25 compatíveis (mostrando 15) | 91 descartadas por incompatibilidade

Digite o ID da peça: CPU0007
INCOMPATÍVEL: processador é AM4, a placa-mãe é AM5
```

## Funcionalidades

- Montagem com **7 tipos de peça**: processador, placa-mãe, memória RAM, placa de vídeo, armazenamento, fonte e gabinete.
- **Ordem livre**: as listas são filtradas pelo que já foi escolhido.
- Busca por nome, por exemplo `ryzen`, `rtx 4060` ou `corsair`.
- Troca e remoção de peças.
- Orçamento opcional, que esconde as peças que estouram o valor.
- Validação final, que aponta o que falta para a montagem funcionar.
- Base com **cerca de 6.800 peças reais**.

## Regras de compatibilidade

| # | Regra | Onde está no código |
|---|-------|---------------------|
| 1 | O soquete do processador é igual ao da placa-mãe (AM4, AM5, LGA1700, LGA1851) | `PlacaMae.motivoRecusaProcessador` |
| 2 | O tipo de memória (DDR4/DDR5) é o que a placa-mãe aceita | `PlacaMae.motivoRecusaMemoria` |
| 3 | O kit de memória tem no máximo o número de slots da placa-mãe | `PlacaMae.motivoRecusaMemoria` |
| 4 | A capacidade do kit não passa do máximo da placa-mãe | `PlacaMae.motivoRecusaMemoria` |
| 5 | A placa-mãe cabe no gabinete (ATX › MicroATX › Mini ITX) | `Gabinete.motivoRecusaPlaca` |
| 6 | Fonte ≥ (TDP do processador + consumo da placa de vídeo + 100 W) × 1,25 | `FonteAlimentacao.motivoRecusaConsumo` |
| 7 | Um HD de 3,5" exige baia de 3,5" no gabinete | `Gabinete.motivoRecusaArmazenamento` |
| 8 | Processador sem vídeo integrado exige placa de vídeo | `Computador.pendencias` |
| 9 | O total não ultrapassa o orçamento definido | `Catalogo.precoMaximo` |

## Como executar

**Requisito:** JDK 8 ou mais recente.

```bash
git clone <url-deste-repositorio>
cd <pasta-do-repositorio>

javac -encoding UTF-8 -d out src/modelo/*.java src/catalogo/*.java src/app/*.java
java -cp out app.Main
```

> Execute a partir da raiz do projeto, porque o programa lê os arquivos da pasta `dados/`.

**Em uma IDE** (IntelliJ, Eclipse ou NetBeans): marque `src` como pasta de código-fonte, execute a classe `app.Main` e confira se o *working directory* é a raiz do projeto.

## Estrutura do projeto

```text
.
├── src/
│   ├── app/          Main e MenuConsole (interação com o usuário)
│   ├── modelo/       Peca (abstrata), 7 subclasses e Computador
│   └── catalogo/     Catalogo (abstrata) e 7 subclasses que leem os CSV
├── dados/            base de peças em CSV (separador ';')
└── ferramentas/
    └── preparar_dados.py   script que gerou a pasta dados/
```

## Conceitos de POO aplicados

| Conceito | Como aparece |
|----------|--------------|
| **Abstração** | `Peca` e `Catalogo` são classes abstratas. Elas definem o que toda peça e todo catálogo precisam ter. |
| **Encapsulamento** | Os atributos são `private`. Os *setters* de `Computador` só são visíveis dentro do pacote `modelo`, então de fora a única forma de instalar uma peça é `instalar(peca)`, que sempre verifica a compatibilidade. |
| **Herança** | 7 tipos de peça herdam de `Peca` (id, nome, preço) e 7 catálogos herdam de `Catalogo` (leitura do CSV). |
| **Polimorfismo** | Cada peça implementa `verificarCompatibilidade()`, `getDetalhes()`, `instalarEm()` e `removerDe()` do seu jeito. Por isso o `Computador` não precisa de `instanceof`. |

```java
// Computador.java: a mesma chamada serve para qualquer tipo de peça
public String instalar(Peca peca) {
    String motivo = peca.verificarCompatibilidade(this);
    if (motivo == null) {
        peca.instalarEm(this);
    }
    return motivo;
}
```

## Origem dos dados

| Categoria | Quantidade |
|-----------|-----------:|
| Processadores | 116 |
| Placas-mãe | 664 |
| Memórias RAM | 2.349 |
| Placas de vídeo | 510 |
| Armazenamento (SSD/HD) | 1.698 |
| Fontes | 498 |
| Gabinetes | 1.017 |

- As peças vêm do dataset público [docyx/pc-part-dataset](https://github.com/docyx/pc-part-dataset) (licença MIT), coletado do PCPartPicker. Os **preços estão em dólar** e correspondem à última atualização do dataset, em julho de 2025.
- O script `ferramentas/preparar_dados.py` filtra as plataformas atuais e completa os campos que o dataset não traz:
  - **Soquete do processador:** deduzido pela microarquitetura. Zen 2/3 → AM4, Zen 4/5 → AM5, Intel 12ª a 14ª geração → LGA1700 e Core Ultra 200 → LGA1851.
  - **Tipo de memória da placa-mãe:** vem do soquete. No LGA1700 ele é deduzido pelo nome do modelo, porque os fabricantes marcam as versões DDR4 com "DDR4" ou "D4". As placas ambíguas ficaram de fora.
  - **Consumo das placas de vídeo:** valores oficiais da NVIDIA (Total Graphics Power) e da AMD (Total Board Power). Por isso o catálogo de placas de vídeo cobre só as linhas RTX 40/50 e RX 7000/9000.

Para gerar a base de novo:

```bash
git clone --depth 1 https://github.com/docyx/pc-part-dataset.git
python3 ferramentas/preparar_dados.py pc-part-dataset/data/csv dados
```

## Limitações conhecidas

O dataset não tem estes dados, então eles **não são verificados**:

- comprimento da placa de vídeo em relação ao gabinete;
- compatibilidade do cooler;
- quantidade de slots M.2;
- necessidade de atualizar a BIOS.

Além disso, a potência recomendada para a fonte é uma **estimativa**. Para processadores Intel, o dataset informa só o TDP base, e o pico real é maior.

## Equipe

- Amanda Oliveira
- Lucas Ferreira

## Créditos

- Dados de peças: [docyx/pc-part-dataset](https://github.com/docyx/pc-part-dataset), licença MIT, © Doc Oliver.
