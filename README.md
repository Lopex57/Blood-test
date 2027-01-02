# Tylo Blood 2.15

[Guia técnico do Tylo Blood](docs/tylo-blood-2.15.md) · [Kotlin e Blood no Android](docs/tylo-blood-2.15.md#kotlin-e-blood-no-android) · [Testes e resultados](docs/tylo-blood-2.15.md#como-validar)

Edição experimental baseada nos 69 arquivos do [Tylo 2.15](https://github.com/Lopex57/Android-Keyboard/commit/b4c9fa3c59c954827aa52fb357360ad8c4943d58). A [cópia inicial](https://github.com/Lopex57/Blood-test/commit/dc6b0616f1f9073ff0f4f325ffb5be0b94cc9bcc) tem a mesma árvore Git, `d91881eb815361a86c59a1f3708aa6f5fbea5e7d`. Este repositório tem histórico próprio.

## Usar no Android

O APK Tylo Blood requer Android 9 ou superior em ARM64. O pacote `br.dita.blood` pode coexistir com o Tylo original. Preferências, permissões, palavras aprendidas e figurinhas ficam separados. Os provedores de imagens e de pacotes do WhatsApp usam o identificador da instalação.

1. Abra **Tylo Blood**, habilite o teclado nos ajustes do Android e selecione **Tylo Blood**.
2. Confira **Blood ativo** no rodapé do aplicativo. Se a biblioteca não carregar ou falhar no teste inicial, o aviso muda para **Modo Java** e a digitação continua pela implementação de referência.
3. No campo de teste, dê dois toques no Shift, escreva uma palavra e desative o Caps Lock. Segure C para digitar Ç e teste a barra de espaço, as sugestões e o ditado. Em um campo de senha, confira se o microfone continua oculto.

## O que roda em Blood

| Arquivo | Responsabilidade |
| --- | --- |
| [precision.blood](blood/core/precision.blood) | Escolha da letra perto das bordas, ajuste pelo movimento e atualização do desvio de toque |
| [typing.blood](blood/core/typing.blood) | Shift e Caps Lock, opções de acentos, correções comuns em português, duplo espaço e deslocamento do cursor |
| [feedback.blood](blood/core/feedback.blood) | Cálculo da intensidade e duração da vibração conforme o motor do aparelho |

O serviço Android, as telas, o reconhecimento de voz, a consulta aos dicionários e o armazenamento continuam em Java. A [ponte JNI](blood/bridge.c) chama o núcleo local. O núcleo recebe posições, parâmetros de edição e, para correção, uma palavra curta por vez. O ditado continua usando o serviço de voz escolhido no Android. A migração ainda não foi medida em um telefone físico.

## Compilar e testar

Ambiente de referência em Linux x86-64 com JDK 17, [Blood 0.0.30](https://github.com/anomalyco/blood/releases/tag/v0.0.30), Clang 19, Android SDK 35, Build Tools 35.0.0, NDK r28c e `zip`. Defina `ANDROID_HOME` e `ANDROID_NDK_HOME` com caminhos absolutos. Deixe `blood`, `clang`, `java`, `javac` e `keytool` no PATH.

```sh
# Testes do teclado em Java, checagem de Blood e comparação via JNI
sh tests/run.sh --blood

# Teste adicional de ARM64 com Bionic. Requer qemu-aarch64
sh tests/arm64.sh

# APK de desenvolvimento com as ferramentas do SDK e NDK
sh blood/apk.sh
```

O APK fica em `blood/build/Tylo-Blood-2.15.apk`. O script usa uma chave de desenvolvimento local no diretório ignorado `blood/build/`. Ela não é uma chave de produção. Para atualizar uma instalação por cima da anterior, use a mesma chave. Se precisar trocar de assinatura, a desinstalação apaga os dados dessa edição.

O projeto também possui configuração para Gradle 8.9. O comando `gradle :app:assembleDebug` chama `blood/build.sh` antes do empacotamento. Para gerar a referência Java sem Blood e sem NDK, use `gradle -PtyloBlood=false :app:assembleDebug`. A referência se chama Tylo Java, usa `br.dita.reference` e aceita Android 8 ou superior. Para rodar só os testes Java, use `sh tests/run.sh`.

O teste de paridade compara os resultados em processos separados com 100 mil toques sintéticos, 10 mil eventos de Shift, acentos, correções, duplo espaço e vibração. O teste ARM64 executa o mesmo arquivo estático usado pela biblioteca do APK. A interface, o serviço de voz e a resposta física do motor exigem validação no aparelho.

## Histórico do Tylo original

O aprendizado de palavras é opcional e fica desligado por padrão. O serviço de voz do sistema pode usar a internet. Sem serviço compatível, a digitação manual permanece disponível.

## 1.2
Segure uma vogal, C ou N e escolha o acento na faixa superior. Arraste o espaço para mover o cursor. Dois espaços rápidos após letra ou número inserem ponto e espaço em texto comum. A vibração segue o sistema.

Para executar os testes locais com JDK 17 ou superior, rode `sh tests/run.sh` na raiz.

## 1.3
Sugestões locais por prefixo e correção de erros frequentes ao tocar em espaço. A lista inicial é pequena. Adicione palavras no Tylo e toque em Salvar. O teclado não aprende automaticamente. Desative cada função separadamente.

## 1.4
Segure a vírgula para emojis, atalhos e área de transferência. Importe manualmente até dez textos. Eles ficam na memória do serviço por uma hora. A estrela preserva um item até encerrar o serviço ou apagá-lo. Não importe senhas. Em Ajustes, salve um atalho por linha como /oi=Olá. Digite /oi e espaço ou selecione o atalho no painel.

## 1.5
O serviço de voz pode fornecer prévias enquanto você fala. Parar solicita a frase final. Cancelar descarta a frase atual e mantém as anteriores. O modo contínuo é optativo e reinicia o reconhecimento após cada resultado, com uma pequena pausa. Erros, silêncio prolongado ou saída do campo encerram o ditado. A disponibilidade das prévias depende do serviço de voz.

## 1.6
Abra Tylo ou segure a vírgula e toque em Ajustes. Configure alto contraste, altura, tamanho de letra e arredondamento. Ajuste a distância para mover o cursor e ligue ou desligue o gesto, a vibração, os acentos por pressão e o duplo espaço. Reabra o teclado para ver as mudanças. Em paisagem, a altura é reduzida para preservar o campo de texto.

## 1.7
A barra superior reúne troca de teclado, menu de ferramentas, sugestões e microfone. O idioma ocupa o centro quando não há sugestões. O Enter permanece branco com texto escuro. Os espaços entre as teclas fazem parte da área de toque.

Para conferir o visual no celular, alterne entre letras, números e acentos. Toque e segure Shift e verifique o traço sob a seta. Confira a tecla de apagar em retrato e paisagem, com o contraste ligado e desligado.

## 1.8
O botão de ditado usa fundo branco e microfone escuro, inclusive com alto contraste ativado.

## 1.9
O microfone branco ficou mais largo e retangular. A tecla cinza de retorno mostra uma seta ou a ação do campo, como Buscar e Enviar. Em texto multilinha a seta insere uma quebra de linha.

## 1.12
Em Tylo → Aparência, escolha Sistema, Claro ou Escuro. Sistema acompanha o Android. A configuração inicial é Escuro. O microfone usa a cor inversa do fundo. A prévia mostra uma fileira de letras.

Ajuste altura e largura separadamente. O teclado permanece centralizado e limita a redução em telas pequenas. Em paisagem a altura é adaptada. Restaurar tamanho padrão recupera as dimensões originais sem alterar tema, letras ou gestos. Reabra o teclado para aplicar. Verifique também sugestões, ditado e painéis nos dois temas.

## 1.13 · Figurinhas
No teclado, segure a vírgula e toque em Figurinhas. Toque em Criar, escolha até 30 imagens e confira a primeira na prévia. O nome e o formato (inteira, quadrada ou circular) serão aplicados a todas. O Tylo cria arquivos WebP estáticos de 512 × 512 com margem transparente e até 100.000 bytes. Não remove o fundo da foto. Uma animação importada vira imagem fixa.

- Toque para inserir uma figurinha em um campo que aceite WebP. Dependendo do aplicativo, o toque pode enviar imediatamente, abrir uma prévia ou inserir uma imagem comum. O histórico registra inserções aceitas pelo editor, sem confirmação de entrega.
- Segure para favoritar. A busca usa os nomes da coleção do Tylo. Não consulta o catálogo do WhatsApp ou GIPHY.
- Abra Pacotes ou Tylo → Minhas figurinhas. Toque em uma imagem para editar, favoritar ou excluir. Para montar um pacote, toque em Selecionar, escolha de 3 a 30 imagens e toque em Adicionar ao WhatsApp. Nomeie o pacote e confirme no WhatsApp. O máximo é dez pacotes.
- Os arquivos ficam no armazenamento privado do Tylo. A partir de Continuar, o provedor de pacotes permite ao WhatsApp consultar os pacotes criados, inclusive se você cancelar a confirmação. Para retirar o acesso, exclua o pacote na aba Pacotes. Isso não apaga cópias previamente compartilhadas. A inserção individual compartilha apenas a imagem escolhida por URI.
- Teste no aparelho com três fotos em retrato e paisagem, uma imagem transparente, busca, favoritas, remoção e importação do pacote. Confira o teclado em um campo de senha e em um campo sem suporte a imagens.

Referências: https://github.com/WhatsApp/stickers/tree/main/Android e https://developer.android.com/develop/ui/views/touch-and-input/image-keyboard

## 1.14
A barra superior exibe o idioma ou as sugestões e o microfone. Segure a vírgula para acessar as ferramentas fora de campos de senha. Para trocar de teclado, abra o aplicativo Tylo e toque em Trocar teclado. Toques rápidos mantêm as funções originais.

## 1.15 · Velocidade tátil
Em Tylo → Toque e gestos, ative Vibrar ao tocar. O seletor oferece pulsos de 32, 22, 14, 9 ou 5 ms. O padrão é a resposta do sistema. Deslize para a direita para encurtar o pulso e toque em Testar vibração para repetir. A escolha é salva neste aparelho.

O app usa a permissão VIBRATE para solicitar o pulso no início do toque. A duração percebida depende do motor e dos ajustes do Android. O controle não muda a taxa de atualização da tela nem o tempo de inserção das letras.

No aparelho, compare os extremos, desative e reative a vibração, reabra o teclado e confira a seleção. Teste espaço, movimento do cursor e acentos por pressão longa.

## 1.16 · Compatibilidade da vibração
O modo padrão volta a usar a resposta tátil nativa do teclado. A opção Vibrar ao tocar continua respeitando sua escolha. Em Gestos, use Testar vibração. Se o Android não responder, confira a vibração de toque e do teclado no sistema. Ative Personalizar duração para usar os cinco tempos da versão 1.15. O valor anterior é preservado e o primeiro ajuste manual usa 22 ms quando não há escolha salva. O aplicativo não consegue verificar fisicamente o movimento do motor.

## 1.17 · Fileira inferior e navegação
A barra de espaço ocupa 47% da última linha. Segure a vogal ou use ?123 → áê para abrir os acentos. A tecla ?123 não abre mais o seletor de teclados. O seletor está no app Tylo → Trocar teclado.

A área de entrada respeita o espaço ocupado pela navegação. O Android gerencia os controles de navegação do sistema. Confira em retrato e paisagem com navegação por gestos e por botões.

## 1.18 · Emojis e figurinhas
Toque na carinha no canto superior esquerdo para abrir o painel. Escolha a aba de emojis ou o adesivo de canto dobrado. A lupa pesquisa localmente na aba atual. Digite o termo e toque em Buscar. Gerenciar abre a coleção de figurinhas. ABC volta às letras. Segurar a vírgula continua dando acesso às ferramentas. O painel fica oculto em campos de senha.

## 1.19
O Tylo oferece a troca de teclado somente nas configurações do aplicativo. A barra de digitação e os painéis não incluem botão ou atalho de troca. A barra de navegação do Android pode exibir um seletor próprio.

## 1.20 · Painéis de emojis e figurinhas
Use as abas inferiores para alternar sem mudar a posição do botão ABC. A busca local fica no topo. Em Figurinhas, use Gerenciar para editar sua coleção e + para importar imagens. Para favoritar, segure uma figurinha. Quando há itens, Todas, Recentes e Favoritas filtram a grade. Limpar busca e Ver todas restauram a lista.

Teste no celular em tema claro e escuro, no tamanho mínimo e no padrão. Verifique a coleção vazia e com itens, as buscas sem resultados, a rolagem das grades e o retorno às letras.

## 1.21 · Ajustes
A tela inicial mostra o estado do Tylo, um campo de teste e os grupos Teclado, Biblioteca e Sistema. A opção de ativação aparece quando o teclado está desabilitado. Trocar teclado continua em Sistema.

Em Aparência, a prévia reflete tema, altura, largura, fonte, contraste e arredondamento. Em telas altas ela permanece visível ao rolar os controles. As alterações são automáticas, exceto no dicionário e nos atalhos, que têm um botão Salvar. O campo de teste não salva o texto.

Para conferir no aparelho, alterne o tema e volte à tela inicial, ajuste o tamanho, teste a vibração e a voz, edite um atalho e verifique as preferências após reabrir o app.

## Tylo 2.0 · Digite no seu ritmo.

O Dita agora se chama Tylo. O pacote br.dita, os dados locais e as preferências foram mantidos. Atualize sem desinstalar a versão anterior.

Em Toque e gestos, ative Vibrar ao tocar e Personalizar intensidade. Deslize entre Muito fraca e Muito forte para sentir cada nível ou use Testar vibração. A duração é configurada separadamente. Ao personalizar só a intensidade, o pulso usa 22 ms. Sem controle de amplitude, a duração varia de 50% a 150% do tempo escolhido. Desative as duas personalizações para voltar à resposta do Android.

## 2.1 · Minhas figurinhas

Use + para criar figurinhas da galeria. Confira o recorte antes de salvar. Toque na figurinha para editar e confirme as alterações em Salvar. Cancelar descarta alterações de nome e favorito. A busca filtra a aba atual. A seleção para o WhatsApp permanece ao alternar entre Todas e Favoritas. Em Pacotes, toque num pacote para revisar as imagens, reenviar ou excluir.

## 2.2 · Cortar e redimensionar

Em Minhas figurinhas, toque em + ou abra uma figurinha e escolha Cortar e redimensionar. Arraste os cantos, mova a área de corte ou ajuste o zoom com dois dedos. O controle de tamanho ajusta a imagem de 20% a 100% dentro do arquivo de 512 × 512. Restaurar desfaz os ajustes. Em lote, o mesmo recorte proporcional vale para todas as imagens. Ao editar uma figurinha salva, Salvar cópia mantém o original e os pacotes intactos.

## 2.3 · Identidade visual

O símbolo e a assinatura minúscula são vetores próprios baseados na prancha Tylo Keyboard. O ícone adaptativo usa fundo claro em degradê, com camada monocromática para ícones temáticos no Android 13+. O launcher determina a máscara. A interface combina Onyx Black (#0B0B0E), Frost White (#FFFFFF), Glass (#F2F2F7) e Slate (#1C1C1E). A tipografia de interface usa pesos e espaçamentos da família sans-serif do Android como aproximação da amostra Tylo Sans. A geometria da marca independe da fonte instalada.

## 2.4 · Linha numérica

A fileira de 1 a 0 aparece por padrão acima do QWERTY, inclusive após atualizar. Para ocultá-la, desligue Linha numérica em Aparência → Teclas. A escolha fica salva e a prévia acompanha a alteração. A página ?123 continua com seus números.

## 2.5 · Precisão do toque
Em Digitação → Precisão do toque, ajuste a sensibilidade e a compensação de movimento. O teclado compara a posição do toque com os centros das letras próximas. Mantém os cliques nativos, os acentos e as áreas fixas nas senhas.

## 2.6 · Adaptação local
Após três correções rápidas elegíveis por região, o teclado aplica um deslocamento limitado a 13% da tecla por eixo. Guarda apenas médias e contagens por lado e orientação. A opção Redefinir aprendizado limpa esses dados. Senhas e campos que proíbem aprendizado ficam de fora.

## 2.7 · Correção contextual
Desligada por padrão. Quando ativa, usa a atualização assíncrona das sugestões para calcular as próximas letras possíveis a partir de duas letras do prefixo. Consulta somente a lista embutida e o dicionário pessoal. Pode funcionar com sugestões visuais desativadas. A preferência é independente da correção de palavras ao pressionar espaço.

## 2.8 · Acentos e cedilha
Segure a letra por 300 ms. Solte C para obter ç ou deslize até uma variante e solte. Saia da faixa e da tecla para cancelar. Shift produz as variantes maiúsculas. Em Toque e gestos → Pressão longa, ajuste o tempo (150–600 ms), a vibração e a tecla Ç dedicada. A segunda fileira usa nove letras por padrão. A página ?123 → áê continua disponível.

## 2.9 · Acentos acima da tecla
Segure uma letra e deslize horizontalmente pela própria fileira. Solte para inserir a opção destacada. A faixa aparece acima do dedo e se ajusta às bordas. A opção padrão continua sobre a tecla de origem. Deslize para fora da área ou para baixo para cancelar.

## 2.10 · Vocabulário offline
A lista FrequencyWords pt_br de 50 mil entradas produz 49.990 termos após filtragem. O índice fica no APK e é carregado fora da thread de digitação. Para regenerar, rode python3 tools/vocabulary.py frequency. Veja os créditos em Privacidade e app/src/main/res/raw/credits.txt.

## 2.11 · Vocabulário ampliado
O índice complementar de 316.670 termos de Python Pro Brasil entra após os resultados da base de frequência. Regere com python3 tools/vocabulary.py expanded. Os índices têm palavras em comum. A licença MPL 2.0 está em app/src/main/res/raw/mpl.txt.

## 2.12 · Aprender palavras
Ativação opcional em Digitação. Até 256 termos de 3 a 32 letras, confirmados por espaço, com contagens locais. Sugestões após duas ocorrências. Não aprende em campos de senha ou que bloqueiem sugestões ou aprendizado. Apagar palavras aprendidas preserva o dicionário manual.

## 2.13 · Próxima palavra
Em Digitação, mantenha Sugestões de palavras e Prever próxima palavra ligados para receber continuações após o espaço. A busca considera até duas palavras anteriores, sem armazenar frases. Usa sequências repetidas de UD Portuguese-Bosque e uma lista de expressões de conversa em tools/conversa.txt. Para regenerar execute python3 tools/phrases.py. Nem toda combinação terá continuação. O aprendizado de palavras é separado e opcional.

## 2.14 · Navegação do teclado
No Android 16 e posteriores o Tylo solicita a ocultação da faixa de navegação do teclado ao anexar e exibir a janela. O sistema decide se aceita. Os gestos e a navegação global ficam inalterados. Se o Android delegar o acesso à troca de teclado, PT na faixa superior abre os ajustes do Tylo. A escolha acontece em Sistema → Trocar teclado.

Validação em aparelho: abrir e fechar o teclado, alternar aplicativos, girar a tela e testar emojis, figurinhas e Voltar. Conferir se a seta e o globo desaparecem sem sobreposição à barra de espaço. Testar também com mais de um teclado habilitado.

## 2.15 · Caps Lock
Toque uma vez no Shift para alternar a caixa da próxima letra. Dois toques rápidos ou uma pressão longa fixam as maiúsculas. A seta com traço indica o bloqueio. Toque de novo para desligar. Um novo campo começa com a capitalização solicitada pelo aplicativo.
