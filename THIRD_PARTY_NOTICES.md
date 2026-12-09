# Avisos de Terceiros (Third-Party Notices)

O código-fonte do Crane System é licenciado sob a [MIT License](LICENSE).
Este projeto utiliza e/ou redistribui os componentes de terceiros listados abaixo, cada um sob sua própria licença.

## Fontes incluídas no repositório

| Componente | Arquivos | Licença |
| --- | --- | --- |
| Montserrat | `src/main/resources/fonts/Montserrat-*.ttf` | SIL Open Font License 1.1 |
| Liberation Sans / Liberation Sans Narrow | `src/main/resources/templates/pdf/assets/fonts/LiberationSans*.ttf` | SIL Open Font License 1.1 |

As fontes são distribuídas sob a **SIL Open Font License, Version 1.1** (https://openfontlicense.org). Elas podem ser usadas, estudadas, modificadas e redistribuídas livremente, desde que o aviso de copyright e o texto da licença acompanhem as cópias, e que as fontes não sejam vendidas isoladamente.

- Montserrat: Copyright 2011 The Montserrat Project Authors (https://github.com/JulietaUla/Montserrat)
- Liberation Fonts: Copyright (c) 2012 Red Hat, Inc., com Reserved Font Name "Liberation" (https://github.com/liberationfonts/liberation-fonts)

## Bibliotecas (dependências Maven)

| Biblioteca | Licença |
| --- | --- |
| OpenJFX / JavaFX (`javafx-controls`, `javafx-fxml`, `javafx-swing`) | GPL v2 com Classpath Exception |
| PostgreSQL JDBC Driver (`org.postgresql:postgresql`) | BSD-2-Clause |
| Google Gson | Apache License 2.0 |
| ControlsFX | BSD-3-Clause |
| OpenHTMLtoPDF (`openhtmltopdf-pdfbox`) | LGPL v2.1 ou posterior |
| Apache PDFBox (dependência transitiva) | Apache License 2.0 |
| JUnit 4 (somente testes) | Eclipse Public License 1.0 |

### Nota sobre a LGPL (OpenHTMLtoPDF)

Ao distribuir binários ou instaladores, mantenha as bibliotecas LGPL como arquivos `.jar` separados (por exemplo, na pasta `app/`), sem agrupá-las em um único JAR executável, para que o usuário possa substituí-las por versões modificadas.

## Imagens e ícones

Este é um **projeto acadêmico, sem fins lucrativos**. Alguns ícones e imagens da interface e dos modelos de PDF (`src/main/resources/images/` e `src/main/resources/templates/pdf/assets/`) foram obtidos de fontes públicas na internet e **pertencem aos seus respectivos autores**. Eles **não** estão cobertos pela licença MIT deste repositório e são mantidos apenas para fins ilustrativos e educacionais.

Se você é o titular dos direitos de alguma imagem e deseja que ela seja removida ou creditada, abra uma *issue* neste repositório ou entre em contato com o autor, e a imagem será substituída ou removida prontamente.

## PostgreSQL portátil (somente em pacotes de distribuição)

O pacote portátil/instalador pode incluir binários do **PostgreSQL**, licenciado sob a **PostgreSQL License** (similar a MIT/BSD). Esses binários **não** fazem parte deste repositório (pasta `pgsql/` ignorada no `.gitignore`). Ao distribuí-los, inclua o arquivo de licença que acompanha o PostgreSQL (https://www.postgresql.org/about/licence/).
