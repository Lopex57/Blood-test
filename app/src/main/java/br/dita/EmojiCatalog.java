package br.dita;
import java.util.*;

final class EmojiCatalog {
 static final class Item {
  final String symbol,description,keywords;
  Item(String entry){
   int i=entry.indexOf(' ');
   symbol=entry.substring(0,i);
   description=entry.substring(i+1);
   keywords=Typing.fold(description);
  }
 }
 private static final List<Item> items=new ArrayList<>();
 static {
  String data="😀 sorriso feliz|😂 rir risada lágrimas|🤣 gargalhada rolando risada|😊 feliz tímido|😍 apaixonado amor|🥰 carinho amor|😘 beijo coração|😎 óculos de sol legal|"+
   "🤔 pensar dúvida|😢 chorar triste|😭 chorando muito|😅 suor alívio|🙃 invertido ironia|😴 sono dormir|😡 raiva bravo|🥳 festa aniversário|"+
   "😄 alegria sorriso|😉 piscar|😁 sorrir dentes|😋 delícia fome|😜 língua brincadeira|🤗 abraço|😇 anjo|😏 sorriso irônico|"+
   "😐 neutro|😒 tédio|🙄 olhos revirados|😬 nervoso|😳 vergonha|😱 susto medo|🤯 surpresa|🤫 silêncio segredo|"+
   "👍 positivo legal sim|👎 negativo não|👏 palmas parabéns|🙌 comemorar|🙏 obrigado oração|🤝 acordo|💪 força|👀 olhos|"+
   "👋 oi tchau|👌 ok|✌️ paz vitória|🤞 sorte|👊 soco|👉 direita|👈 esquerda|👇 baixo|"+
   "❤️ coração vermelho amor|💙 coração azul|💚 coração verde|💛 coração amarelo|🖤 coração preto|💜 coração roxo|💔 coração partido|💕 corações amor|"+
   "✨ brilho|🔥 fogo|🎉 festa aniversário|✅ certo ok|🚀 foguete|💡 ideia|⭐ estrela|💯 cem|"+
   "🐶 cachorro|🐱 gato|🐵 macaco|🙈 vergonha macaco|🐼 panda|🌻 girassol|🌹 rosa flor|🍀 sorte trevo|"+
   "☀️ sol|🌙 lua|🌈 arco íris|⚽ futebol bola|🎵 música|🍕 pizza|🍔 lanche|☕ café";
  for(String entry:data.split("\\|"))items.add(new Item(entry));
 }
 static List<Item> find(String query){
  String filter=Typing.fold(query.trim());
  List<Item> result=new ArrayList<>();
  for(Item item:items)if(item.keywords.contains(filter))result.add(item);
  return result;
 }
}
