# Tylo Blood 2.15

[Voltar ao README](../README.md) · [Comparação com Kotlin](#kotlin-e-blood-no-android) · [Arquitetura](#arquitetura) · [Funções nativas](#as-dez-funções-nativas) · [Compilação](#como-compilar) · [Testes](#como-validar) · [Diagnóstico](#diagnóstico)

O Tylo é um teclado Android para português do Brasil. A edição **Tylo Blood** preserva o teclado da versão 2.15 e permite executar dez operações de digitação em código nativo. O usuário continua vendo a mesma interface. Para descobrir qual implementação está em uso, abra **Tylo Blood** e confira o rodapé da tela inicial.

| O que aparece | O que significa |
| --- | --- |
| **Blood ativo** | O aplicativo carregou `libtylo.so` e verificou duas operações, Shift e cedilha. As funções migradas podem usar a biblioteca. |
| **Modo Java** | A edição Blood iniciou com a implementação Java de referência. A digitação continua disponível. |
| **Tylo 2.15 · Digite no seu ritmo.** | É o rodapé das edições Java. Confira o nome do aplicativo ou o pacote para distinguir a original da referência. |

## Versões comparadas

O [Tylo 2.15 original](https://github.com/Lopex57/Android-Keyboard/tree/b4c9fa3c59c954827aa52fb357360ad8c4943d58) foi escrito em **Java**. A [cópia inicial no Blood-test](https://github.com/Lopex57/Blood-test/commit/dc6b0616f1f9073ff0f4f325ffb5be0b94cc9bcc) preserva os 69 arquivos da origem. Ambas têm a árvore Git `d91881eb815361a86c59a1f3708aa6f5fbea5e7d`. O [PR de integração](https://github.com/Lopex57/Blood-test/pull/1) introduziu Blood e a ponte em C.

Este guia descreve a [revisão 523b40a](https://github.com/Lopex57/Blood-test/tree/523b40af4cc94c4e7d3c4c856ae8addc32a26112). Os dois projetos examinados não contêm código-fonte Kotlin. A comparação com Kotlin abaixo mostra como a mesma regra poderia ser implementada no Android.

| Característica | Tylo original | Tylo Java de referência | Tylo Blood |
| --- | --- | --- | --- |
| Onde compilar | [Android-Keyboard](https://github.com/Lopex57/Android-Keyboard/blob/b4c9fa3c59c954827aa52fb357360ad8c4943d58/app/build.gradle) | [Blood-test](../app/build.gradle) com `-PtyloBlood=false` | [Blood-test](../app/build.gradle) por padrão |
| Identificador de instalação | `br.dita` | `br.dita.reference` | `br.dita.blood` |
| Versão do APK | `2.15` | `2.15` | `2.15-blood` |
| Android mínimo | 8.0, API 26 | 8.0, API 26 | 9, API 28 |
| Código de digitação | Java | Java, com os mesmos pontos de chamada da edição Blood | Java e dez operações em Blood via C/JNI |
| Dependência de CPU do núcleo | Sem biblioteca nativa do Tylo | Sem biblioteca nativa do Tylo | `arm64-v8a` |
| Serviço, telas, ditado e figurinhas | Java | Java | Java |

As três instalações têm identificadores distintos. É possível mantê-las lado a lado em um aparelho compatível. Cada uma tem seu próprio conjunto de preferências, permissões, palavras aprendidas e figurinhas. A instalação da edição Blood não importa esses dados automaticamente.

**Para comparar o comportamento dos dois núcleos**, use Tylo Java e Tylo Blood gerados da mesma revisão deste repositório. Selecione o mesmo tema, tamanho, sensibilidade, configuração de Ç e vibração. Comece com a adaptação e o aprendizado de palavras desligados ou com os dados de teste equivalentes.

## Kotlin e Blood no Android

Aqui, Kotlin significa **Kotlin/JVM para Android**, que pode chamar classes Java diretamente. [Kotlin/Native](https://kotlinlang.org/docs/native-overview.html) é outra opção de compilação e fica fora desta comparação.

| Decisão de engenharia | Como seria em Kotlin/JVM | Como funciona em Tylo Blood |
| --- | --- | --- |
| Implementar uma regra | Uma função Kotlin pode receber valores ou objetos Java e devolver o resultado diretamente. | A função Blood publica uma assinatura compatível com C. O adaptador JNI converte os valores entre a JVM e a biblioteca. |
| Integrar com o Android | Uma classe Kotlin pode estender `InputMethodService`, receber eventos e usar `InputConnection`. | A classe `Keyboard` em Java controla o serviço, interpreta os eventos e escreve no editor. Blood recebe parâmetros específicos. |
| Compilar e distribuir | O código Kotlin/JVM pode seguir o fluxo de bytecode e DEX junto com Java. Uma regra escrita só em Kotlin dispensa uma biblioteca nativa própria. | O compilador Blood gera `libtylo.a` e `tylo.h`. O Clang do NDK liga a ponte em C e produz `libtylo.so`, incluída no APK junto com o DEX. |
| Lidar com texto | Uma função pode usar `String` e explicitar a ausência de uma correção com `String?`. | A ponte recebe uma string Java, envia bytes ao núcleo e monta uma nova string a partir de unidades UTF-16. Tamanho e codificação fazem parte do contrato. |
| Controlar estado | Um objeto pode guardar o último toque e decidir a próxima transição. | Java guarda o estado e os horários. Blood calcula a próxima transição com os valores recebidos. |
| Testar | Testes JVM podem executar regras puras. A integração com o editor exige testes Android. | Há testes Blood, comparação Java/JNI no computador, teste de código ARM64 e validação manual do teclado. |
| Manter compatibilidade | O nível mínimo depende das APIs e dependências escolhidas para o aplicativo. | A combinação atual de compilador, NDK e scripts gera uma única arquitetura para API 28 ou superior. |
| Avaliar desempenho | Uma chamada direta evita a conversão de parâmetros pela JNI. | A biblioteca executa código nativo. A travessia JNI e as conversões também consomem tempo. O custo total depende da operação e do aparelho. |

Referências da plataforma — [interoperabilidade de Kotlin com Java](https://kotlinlang.org/docs/java-interop.html), [compilação para DEX](https://developer.android.com/tools/d8), [orientações de JNI](https://developer.android.com/ndk/guides/jni-tips) e [alvos de Blood 0.0.30](https://github.com/anomalyco/blood/blob/v0.0.30/docs/targets.md).

### A mesma regra de Caps Lock nas duas linguagens

Um toque em Shift alterna a próxima letra. O segundo toque dentro do intervalo do sistema fixa as maiúsculas. Um toque com o bloqueio ativo o desliga. O estado vale `0` para minúsculas, `1` para maiúscula temporária e `2` para Caps Lock. O intervalo `-1` informa que não há toque anterior válido.

**Kotlin/JVM** · Exemplo didático independente do APK.

```kotlin
fun shift(state: Int, elapsed: Long, timeout: Int): Int {
    if (state == 2) return 0
    if (elapsed >= 0 && elapsed <= timeout.toLong()) return 2
    return if (state == 0) 1 else 0
}
```

**Blood** · Função usada pelo projeto em [typing.blood](../blood/core/typing.blood).

```blood
@export("tylo_shift")
pub fn shift(state: i32, elapsed: i64, timeout: i32) -> i32 {
    if state == 2 { return 0 }
    if elapsed >= 0 && elapsed <= timeout.to_i64() { return 2 }
    if state == 0 { 1 } else { 0 }
}
```

| Estado inicial | Tempo desde o toque anterior | Limite de exemplo | Resultado |
| --- | --- | --- | --- |
| Minúsculas | Sem toque anterior | 300 ms | Maiúscula temporária |
| Maiúscula temporária | 300 ms | 300 ms | Caps Lock |
| Maiúscula temporária | 301 ms | 300 ms | Minúsculas |
| Caps Lock | Qualquer | 300 ms | Minúsculas |

Na prática, [Keyboard.java](../app/src/main/java/br/dita/Keyboard.java) usa `ViewConfiguration.getDoubleTapTimeout()`. Os 300 ms são um valor de teste. [ShiftState.java](../app/src/main/java/br/dita/ShiftState.java) registra o toque anterior, cancela a sequência ao digitar outra tecla e preserva o bloqueio após inserir uma letra. Segurar Shift ativa o bloqueio diretamente em Java.

## Arquitetura

O Android trata o teclado como um serviço de entrada, ou IME. O [manifesto](../app/src/main/AndroidManifest.xml) registra `Keyboard` com a permissão `BIND_INPUT_METHOD`. A [configuração do IME](../app/src/main/res/xml/ime.xml) declara o idioma e a tela de ajustes. A [documentação do Android sobre teclados](https://developer.android.com/develop/ui/views/touch-and-input/creating-input-method) descreve o papel desse serviço.

O fluxo abaixo acompanha uma letra tocada perto da borda, com a precisão ativada e sem correção manual em andamento.

```mermaid
sequenceDiagram
    participant K as Keyboard
    participant P as Precision
    participant J as BloodCore e JNI
    participant B as Núcleo Blood
    participant E as Editor Android
    K->>P: Tecla, posição, contato e contexto
    alt Biblioteca ativa
        P->>J: choose(...)
        J->>B: tylo_choose(...)
        B-->>J: Código da letra
        J-->>P: Letra validada
    else Implementação Java
        P->>P: Calcula a letra em Java
    end
    P-->>K: Letra escolhida
    K->>E: Aplica maiúsculas e chama commitText
    K->>K: Atualiza Shift e sugestões
```

### Ativação e retorno ao Java

1. O [Gradle](../app/build.gradle) define `BuildConfig.TYLO_BLOOD`. Com a opção desligada, [BloodCore.java](../app/src/main/java/br/dita/BloodCore.java) pula o carregamento da biblioteca.
2. Na edição Blood, `System.loadLibrary("tylo")` procura `libtylo.so`. O teste inicial espera `shift(1, 100, 300) == 2` e `accents('c')` igual a `"ç"`.
3. Se o teste falhar ou ocorrer `LinkageError` durante a inicialização, `BloodCore.ENABLED` fica falso. A escolha permanece fixa durante a vida daquela classe no processo. [Setup.java](../app/src/main/java/br/dita/Setup.java) exibe o resultado no rodapé.

O teste inicial cobre duas chamadas. Uma falha posterior em outra função nativa pode interromper o processo. O modo Java também não resolve incompatibilidades de instalação, como tentar instalar o APK ARM64 em um aparelho sem essa arquitetura.

### Onde fazer cada alteração

| Objetivo | Código responsável |
| --- | --- |
| Mudar a posição de uma tecla, o Enter ou o microfone | [Keyboard.java](../app/src/main/java/br/dita/Keyboard.java), [Appearance.java](../app/src/main/java/br/dita/Appearance.java) e [KeyPreview.java](../app/src/main/java/br/dita/KeyPreview.java) |
| Ajustar tema, tamanho, preferências e ativação | [Setup.java](../app/src/main/java/br/dita/Setup.java) e [TyloStyle.java](../app/src/main/java/br/dita/TyloStyle.java) |
| Mudar critérios de seleção de letras | [Precision.java](../app/src/main/java/br/dita/Precision.java) e [precision.blood](../blood/core/precision.blood) |
| Mudar correções, acentos, gestos do cursor ou Shift | [Typing.java](../app/src/main/java/br/dita/Typing.java), [ShiftState.java](../app/src/main/java/br/dita/ShiftState.java), [Appearance.java](../app/src/main/java/br/dita/Appearance.java) e [typing.blood](../blood/core/typing.blood) |
| Ampliar sugestões e prever palavras | [Lexicon.java](../app/src/main/java/br/dita/Lexicon.java), [NextWords.java](../app/src/main/java/br/dita/NextWords.java) e [ferramentas de geração](../tools/) |
| Ajustar a sensação de vibração | [TouchSpeed.java](../app/src/main/java/br/dita/TouchSpeed.java), [feedback.blood](../blood/core/feedback.blood) e [TouchPulse.java](../app/src/main/java/br/dita/TouchPulse.java) |
| Editar emojis, figurinhas e pacotes | [MediaView.java](../app/src/main/java/br/dita/MediaView.java), [StickerActivity.java](../app/src/main/java/br/dita/StickerActivity.java), [Stickers.java](../app/src/main/java/br/dita/Stickers.java) e [PackProvider.java](../app/src/main/java/br/dita/PackProvider.java) |

## As dez funções nativas

O nome exibido na primeira coluna é a chamada em [BloodCore.java](../app/src/main/java/br/dita/BloodCore.java). Na biblioteca, cada método tem uma entrada JNI chamada `Java_br_dita_BloodCore_<nome>`. A [ponte em C](../blood/bridge.c) chama o símbolo Blood correspondente, como `tylo_shift`. O [mapa de exportação](../blood/exports.map) mantém as funções internas fora da interface pública da biblioteca compartilhada.

| Método | Módulo Blood | Entrada relevante | Saída para Java |
| --- | --- | --- | --- |
| `choose` | `precision` | Letra, desvios X/Y, contato, sensibilidade, máscara e presença de Ç | Código da letra escolhida |
| `motion` | `precision` | Deslocamento entre pressionar e soltar, por eixo | Parcela do deslocamento a incorporar |
| `adapt` | `precision` | Desvio anterior e erro observado | Novo desvio limitado |
| `shift` | `typing` | Estado, intervalo e limite de toque duplo | Estado 0, 1 ou 2 |
| `period` | `typing` | Validade dos dois últimos caracteres e intervalo em ms | Permissão para substituir o espaço por ponto e espaço |
| `cursor` | `typing` | Deslocamentos, tamanho do passo, tolerância e gesto em curso | Número inteiro de passos, com sinal |
| `accents` | `typing` | Código da letra minúscula | Variantes em minúsculas ou `null` se ausentes |
| `correct` | `typing` | Palavra em minúsculas | Substituição conhecida ou `null` para manter a original |
| `amplitude` | `feedback` | Intensidade e suporte do motor | Amplitude de 42 a 255 ou `-1` para o padrão |
| `pulse` | `feedback` | Velocidade, intensidade e suporte do motor | Duração do pulso em ms |

### Como o teclado decide entre duas letras

[Keyboard.preciseKey](../app/src/main/java/br/dita/Keyboard.java) mede o ponto de contato em relação ao centro da tecla. A largura da tecla e a altura da linha são as unidades dos eixos. A decisão usa uma pontuação geométrica. O teclado não mede a porcentagem da superfície do dedo sobre cada letra.

1. **Movimento.** Quando habilitado, `motion` limita a variação entre o início e o fim do toque a ±0,32 por eixo e aproveita 32% dessa variação.
2. **Centro.** Se os dois desvios absolutos forem inferiores a 0,31, `Precision.choose` conserva a letra em Java. Mesmo com Blood ativo, essa decisão central evita chamar `tylo_choose`.
3. **Bordas.** Para a letra original e as vizinhas, o núcleo compara distâncias horizontais e verticais ajustadas pelas dimensões do contato. A menor pontuação vence. A segunda fileira distribui nove letras no espaço de dez quando Ç está disponível só por pressão longa.
4. **Sensibilidade.** O núcleo desconta 0,46, 0,20 ou 0,03 da pontuação da tecla original nos níveis baixo, equilibrado e alto. Um desconto maior torna a troca por uma vizinha menos provável.
5. **Contexto opcional.** Java constrói uma máscara de letras a partir de um prefixo de 2 a 32 caracteres, da lista embutida e do dicionário pessoal. Uma candidata presente na máscara recebe desconto de 0,72. A correção contextual vem desligada e pode funcionar com as sugestões visuais ocultas.

Um [teste do núcleo](../blood/core/precision.blood) toca **A** com desvio horizontal de `0.525`, sem desvio vertical, com contato unitário e Ç dedicada. O nível baixo conserva **A** e o alto escolhe **S**. O teste fixa as mesmas coordenadas para isolar o efeito da sensibilidade.

**Adaptação local.** Quando o usuário apaga uma letra e toca uma vizinha em até 1.500 ms, Java verifica se a correção é elegível. `adapt` combina 82% da média anterior com 18% do erro limitado a ±0,24. O deslocamento final fica entre −0,13 e +0,13. O teclado guarda médias e contagens por lado e orientação em `touch_offsets` e aplica o ajuste após três ocorrências na região.

### Acentos, correção e sugestões

| Ação | Caminho de execução |
| --- | --- |
| Segurar A ou C | Blood devolve `áàâã` ou `ç`. Java aplica a caixa, posiciona a faixa acima do dedo e identifica a escolha ao soltar. |
| Digitar `Voce` e tocar espaço | Com a autocorreção ativa e sem exceção pessoal, Java consulta `correct("voce")`, recebe `você` e restabelece a inicial maiúscula. |
| Digitar `fotossint` | A consulta por prefixo em Java pode sugerir `fotossíntese` a partir dos índices locais. A tabela de correções em Blood tem outra função. |
| Digitar `bom ` | [NextWords.java](../app/src/main/java/br/dita/NextWords.java) busca uma continuação como `dia`. A consulta considera até duas palavras e tenta a última se o par não estiver na tabela. |
| Tocar espaço duas vezes | Java verifica se há letra ou dígito seguido de espaço. Blood aceita intervalos de 0 a 450 ms, inclusive. Java faz a substituição no editor. |
| Arrastar a barra de espaço | Java fornece o passo e a tolerância de movimento. Blood verifica a predominância horizontal no início e devolve passos inteiros. |

[Typing.java](../app/src/main/java/br/dita/Typing.java) respeita o dicionário pessoal antes de chamar a correção nativa. A versão atual encaminha palavras com 3 a 7 unidades UTF-16. A tabela em Blood trata erros frequentes, como `tecldao`, `nao` e `reuniao`. Para ampliar a tabela, confira também esse limite em Java.

As sugestões usam até três posições. A correção, as palavras pessoais e aprendidas, os índices de frequência e de vocabulário ampliado e a lista embutida participam da busca. As bases ficam em [res/raw](../app/src/main/res/raw/) e são carregadas em segundo plano. Consulte os [créditos dos dados](../app/src/main/res/raw/credits.txt), o [gerador de vocabulário](../tools/vocabulary.py) e o [gerador de continuações](../tools/phrases.py) antes de atualizar esses recursos.

### Vibração

Quando velocidade e intensidade seguem o sistema, [TouchPulse.java](../app/src/main/java/br/dita/TouchPulse.java) usa a resposta tátil do Android. Com personalização, o núcleo calcula os parâmetros e o Android aciona o motor. As duas escalas são independentes.

| Nível | Duração personalizada | Amplitude personalizada |
| --- | --- | --- |
| 0 | 32 ms | 42 |
| 1 | 22 ms | 85 |
| 2 | 14 ms | 140 |
| 3 | 9 ms | 200 |
| 4 | 5 ms | 255 |

Ao personalizar só a intensidade, a base é 22 ms. Se o motor não aceitar ajuste de amplitude, a duração varia de 50% a 150% da base. Por exemplo, 32 ms com intensidade máxima passam para 48 ms. Esses valores controlam o pulso físico. Para avaliar o tempo até a letra aparecer, é preciso medir o caminho completo de entrada.

## Dados e limites da integração

- **Texto na JNI.** O núcleo recebe parâmetros numéricos na maior parte das chamadas. Para `correct`, a ponte lê uma palavra com `GetStringUTFChars` e libera os bytes com `ReleaseStringUTFChars`. A implementação usa a compatibilidade entre UTF-8 modificado e UTF-8 para as entradas da tabela atual.
- **Retorno de texto.** A ponte reserva quatro unidades UTF-16 para variantes e dezesseis para correções. `write_text` grava uma unidade por caractere da tabela atual. Antes de incluir caracteres que exijam pares substitutos, como muitos emojis, é preciso adaptar a conversão e os limites.
- **Senhas.** O serviço usa o tipo de campo informado pelo aplicativo. Quando identifica senha, evita consultar o contexto para sugestões, desativa o ditado e deixa de aplicar a seleção adaptativa de letras. `IME_FLAG_NO_PERSONALIZED_LEARNING` também impede a personalização nos campos que o solicitam.
- **Vocabulário.** O aprendizado de palavras é opcional e começa desligado. Guarda até 256 termos de 3 a 32 letras com suas contagens. Um termo se torna elegível para sugestões após duas ocorrências. Esse histórico é separado do ajuste de toque.
- **Ditado.** [Keyboard.listen](../app/src/main/java/br/dita/Keyboard.java) solicita reconhecimento em `pt-BR` e usa `RECORD_AUDIO`. O [serviço de reconhecimento do Android](https://developer.android.com/reference/android/speech/SpeechRecognizer) pode usar servidores externos. A biblioteca Blood não recebe o áudio.
- **Figurinhas.** O [provedor de imagens](../app/src/main/java/br/dita/MediaProvider.java) concede acesso por URI. O [provedor de pacotes](../app/src/main/java/br/dita/PackProvider.java) exige a permissão de leitura de figurinhas do WhatsApp. Os identificadores usam o `applicationId` da edição instalada.

## Como compilar

O caminho verificado usa Linux x86-64, JDK 17, [Blood 0.0.30](https://github.com/anomalyco/blood/releases/tag/v0.0.30), Clang 19, Android SDK Platform 35, Build Tools 35.0.0, NDK r28c e `zip`. Para o teste ARM64 no computador, instale também `qemu-aarch64`. O [manifesto do pacote Blood](../blood/core/package.blood) fixa a versão do compilador, separadamente da versão do teclado.

### Preparação

Execute os comandos na raiz do repositório. Ajuste os caminhos para a instalação do seu SDK e do seu NDK. O exemplo pressupõe que `blood`, `clang` e as ferramentas do JDK estejam no `PATH`.

```sh
export ANDROID_HOME="$HOME/Android/Sdk"
export ANDROID_NDK_HOME="$ANDROID_HOME/ndk/28.2.13676358"

blood --version
java -version
clang --version
test -f "$ANDROID_HOME/platforms/android-35/android.jar"
test -x "$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/linux-x86_64/bin/aarch64-linux-android28-clang"
```

### APK com o SDK e o NDK

```sh
sh blood/apk.sh
```

1. [build.sh](../blood/build.sh) compila o pacote `tylo` para `android-arm64` e gera o arquivo estático `libtylo.a` e o cabeçalho `tylo.h` em `blood/build/arm64-v8a-obj/`.
2. O Clang do NDK liga o arquivo ao [adaptador JNI](../blood/bridge.c). A saída é `blood/build/jniLibs/arm64-v8a/libtylo.so`.
3. [apk.sh](../blood/apk.sh) processa o manifesto e os recursos, gera `BuildConfig`, compila Java, cria o DEX e inclui a biblioteca e os avisos de licença. O script alinha o APK, assina com uma chave de desenvolvimento local e verifica o pacote.

O arquivo final fica em `blood/build/Tylo-Blood-2.15.apk`. A chave de desenvolvimento é criada em `blood/build/tylo-blood.keystore`. Guarde-a fora do controle de versão se precisar atualizar essa instalação. A chave da edição original não é necessária.

### Alternativa com Gradle

A configuração usa Gradle 8.9 e Android Gradle Plugin 8.7.3. O projeto usa o comando `gradle` instalado no computador. Escolha um comando por compilação.

```sh
# Edição Blood com a tarefa buildTyloBlood antes de preBuild
gradle :app:assembleDebug

# Referência Java para comparar as mesmas regras sem carregar a biblioteca
gradle -PtyloBlood=false :app:assembleDebug
```

Copie o primeiro APK de `app/build/outputs/apk/debug/` antes de compilar o segundo, pois ambos usam a mesma pasta de saída. A rota Gradle pode usar uma chave de depuração diferente da criada por `apk.sh`.

### Instalação e verificação

Em um aparelho de teste com depuração USB autorizada, use o ADB do Android SDK Platform Tools. O primeiro comando deve listar `arm64-v8a`. O segundo deve mostrar API 28 ou superior.

```sh
adb shell getprop ro.product.cpu.abilist
adb shell getprop ro.build.version.sdk
adb install -r blood/build/Tylo-Blood-2.15.apk
adb shell ime list -a
```

Abra **Tylo Blood**, habilite-o na lista de teclados do Android e escolha a edição desejada no seletor. Confira o rodapé. O componente esperado é `br.dita.blood/br.dita.Keyboard`. O identificador do aplicativo mudou, mas o pacote das classes Java continua sendo `br.dita`. Isso explica também o prefixo dos símbolos JNI.

## Como validar

Para executar a sequência completa, siga os pré-requisitos de compilação. A primeira linha exige apenas o JDK e o ambiente de shell. O teste JNI usa o cabeçalho `jni.h` do NDK mesmo quando roda no Linux.

```sh
sh tests/run.sh
sh tests/run.sh --blood
sh tests/arm64.sh
sh blood/apk.sh
```

### O que foi verificado na revisão 523b40a

| Verificação | Resultado observado | O que demonstra |
| --- | --- | --- |
| [Testes Java](../tests/Checks.java) e [verificação de recursos](../tests/Icons.java) | Passaram, incluindo 20 ícones, logotipo e símbolo adaptativo | Comportamento de referência, regras de digitação e presença dos recursos |
| `blood check`, `blood test` e `blood lint` | Cinco testes passaram, sem apontamentos do analisador | Regras isoladas nos três módulos Blood |
| [Paridade](../tests/Parity.java) com `-Xcheck:jni` | Saídas idênticas nas amostras | Mesmos resultados em Java e na biblioteca nativa do computador para as entradas exercitadas |
| [Teste ARM64](../tests/arm64.c) com [QEMU](../tests/arm64.sh) | `Android ARM64 OK` | Execução do arquivo estático Android ligado com Bionic, incluindo mil correções de `nãp` |
| APK pela rota `blood/apk.sh` | Assinatura v3 e alinhamento de 16 KiB verificados, dez entradas JNI encontradas | Empacotamento de `lib/arm64-v8a/libtylo.so` com o aplicativo |
| Exemplo Kotlin deste guia | 5.418 resultados iguais aos de `BloodCore.shift` | Equivalência da transição de Shift nos casos descritos abaixo |

[tests/run.sh](../tests/run.sh) inicia processos separados para Java e Blood. A semente fixa `215` gera 50 mil toques sem a tecla Ç dedicada e 50 mil com ela. O teste compara letra escolhida, adaptação, movimento e cursor. Também cobre 10 mil eventos de Shift, correções com e sem exceção pessoal, acentos, duplo espaço e vibração. `cmp` compara as saídas byte a byte. O teste falha se uma execução que deveria usar Blood acabar em modo Java.

A validação pontual do exemplo Kotlin foi feita fora da suíte do aplicativo. O compilador Kotlin/JVM 1.9.23 compilou a função deste guia. A comparação chamou a função Kotlin e a biblioteca do computador via JNI para cada combinação de três estados, três limites de tempo (200, 300 e 500 ms) e 602 intervalos inteiros (−1 a 600 ms). O exemplo não integra o APK.

**Limites da validação.** O QEMU executou o código ARM64 do núcleo, sem iniciar a interface do Android. A compilação verificada do APK usou o SDK e o NDK diretamente. A tentativa com Gradle ficou sem acesso ao plugin Android no ambiente de teste. Os resultados acima não medem tempo de resposta, taxa de erros com usuários, memória ou consumo de bateria.

### Roteiro de comparação em aparelho

| Ação | Resultado esperado |
| --- | --- |
| Alternar entre Tylo Java e Tylo Blood no mesmo campo | Os dois aceitam digitação. O rodapé da edição Blood indica o núcleo ativo. |
| Tocar Shift duas vezes, digitar `ABC DEF` e tocar Shift uma vez | O bloqueio permanece durante a frase e desliga no toque seguinte. |
| Segurar A e C com e sem Caps Lock | A faixa abre acima do dedo e respeita a caixa, inclusive `ç` e `Ç`. |
| Com autocorreção ligada, digitar `nao` e espaço, depois repetir com `nao` cadastrado no dicionário pessoal | A primeira entrada vira `não`. A exceção pessoal preserva `nao`. |
| Digitar `bom ` com a previsão ativa e aguardar o carregamento dos índices | A barra pode oferecer `dia` como continuação. |
| Deslizar o espaço para a esquerda e tocar espaço duas vezes após uma letra | O cursor recua no gesto. Na segunda ação, aparece ponto seguido de espaço dentro do intervalo válido. |
| Testar os extremos de vibração e ditar uma frase curta | A resposta depende do motor e do serviço de voz do dispositivo. Verifique também o cancelamento do ditado. |
| Entrar em um campo de senha de teste, sem usar credenciais reais | O teclado oculta o microfone e as sugestões quando o aplicativo identifica corretamente o campo. |
| Criar uma figurinha na edição Blood e abrir o Tylo original | A figurinha permanece na coleção da instalação que a criou. |

Para investigar uma diferença de velocidade, mantenha o mesmo aparelho, editor, orientação e ajuste de vibração. Separe o primeiro uso após carregar o processo da digitação com o teclado já aberto. Meça o intervalo entre liberar a tecla e chamar `commitText` e, em separado, o tempo até o editor exibir o caractere. Compare a mediana e o percentil 95 de cada edição. Registre tempos e contagens sem armazenar o texto digitado.

## Diagnóstico

| Sintoma | Como investigar |
| --- | --- |
| A tela mostra **Modo Java** | Confira o pacote instalado, a presença de `libtylo.so` e os símbolos de `shift` e `accents`. Rode os testes com `--blood` para separar falhas de lógica de problemas no aparelho. |
| A instalação falha por arquitetura | Confira a lista de ABIs no ADB. A compilação atual exige `arm64-v8a`. A referência Java é uma forma de testar a interface em outro alvo. |
| O Android recusa a atualização por assinatura | Verifique se o APK anterior veio do Gradle ou do script. Use a mesma chave para atualizar. Desinstalar apaga os dados privados daquela instalação. |
| `jni.h` ou o compilador Android não foi encontrado | Verifique se `ANDROID_NDK_HOME` aponta para a pasta da versão do NDK, onde está `source.properties`. |
| `gradle` não resolve o plugin do Android | Confira o acesso aos repositórios de [settings.gradle](../settings.gradle). Com os kits locais instalados, `sh blood/apk.sh` permite verificar o APK independentemente do Gradle. |
| Uma correção nova funciona só em Java | Confira os limites de tamanho em `Typing.correct`, a tabela `replacement` em Blood e o buffer em `bridge.c`. Acrescente o caso a `Parity.java`. |
| O GitHub destaca Java | O [Linguist](https://github.com/github-linguist/linguist/blob/main/docs/how-linguist-works.md) calcula a distribuição pelos bytes reconhecidos. Na revisão analisada há 32 arquivos Java e quatro arquivos `.blood`, incluindo o manifesto. A [lista de linguagens consultada](https://github.com/github-linguist/linguist/blob/main/lib/linguist/languages.yml) ainda não cadastrava essa extensão. O rodapé do app informa qual implementação foi carregada. |

Para inspecionar o APK do script sem instalar no aparelho, execute os comandos abaixo no Linux.

```sh
apk=blood/build/Tylo-Blood-2.15.apk
bt="$ANDROID_HOME/build-tools/35.0.0"
"$bt/apksigner" verify --verbose "$apk"
"$bt/zipalign" -P 16 -c 4 "$apk"
unzip -l "$apk" | grep 'lib/arm64-v8a/libtylo.so'
readelf --dyn-syms --wide blood/build/jniLibs/arm64-v8a/libtylo.so | grep Java_br_dita_BloodCore_
```

## Manutenção do núcleo

Ao alterar uma regra já migrada, acrescente primeiro uma entrada de teste que capture o comportamento esperado. Atualize a implementação Java de referência e o módulo Blood correspondente. Se a nova regra mudar intencionalmente o comportamento, registre o motivo e o resultado esperado no teste.

Ao adicionar uma nova operação à interface nativa, confira os seguintes pontos.

1. Defina uma função com `@export("tylo_nome")` e testes no módulo apropriado. O [guia de interoperabilidade do Blood](https://github.com/anomalyco/blood/blob/v0.0.30/docs/guide/ffi.md) descreve os tipos permitidos.
2. Gere o cabeçalho com `sh blood/build.sh host`. Confira os tipos, as unidades e os limites em `blood/build/host-obj/tylo.h`. Esse arquivo é gerado automaticamente.
3. Implemente `JNI(nome)` em [bridge.c](../blood/bridge.c) e declare o método `static native` em [BloodCore.java](../app/src/main/java/br/dita/BloodCore.java). Defina como representar uma resposta vazia ou inválida.
4. No ponto de chamada, preserve o caminho de referência quando `BloodCore.ENABLED` for falso. Mantenha o acesso ao editor, às permissões e ao ciclo de vida do serviço na camada Android.
5. Cubra o novo contrato em [Parity.java](../tests/Parity.java) e [arm64.c](../tests/arm64.c). Execute a sequência de validação e confirme a integração no aparelho.

Ao mudar o identificador, a versão ou os níveis de API, revise tanto [app/build.gradle](../app/build.gradle) quanto [blood/apk.sh](../blood/apk.sh). O segundo caminho gera o manifesto e o `BuildConfig` por conta própria.
