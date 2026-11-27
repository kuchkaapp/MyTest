using System;
using System.Collections.Generic;
using System.Linq;
using UnityEngine;
using UnityEngine.UI;
using TMPro;

[Serializable] public class PlateData {
    public string id, text, region, regionName;
    public int country, type, rarity, price;
    public bool fav;
    public List<string> bonusTags = new List<string>();
}
[Serializable] public class MissionData { public int kind,target,progress; public bool claimed; }
[Serializable] public class GameSave {
    public int rub=500, usd=0, totalRolls=0, totalSold=0, manualSells=0, safeCapacity=5;
    public int[] byRarity=new int[5], byType=new int[5];
    public List<PlateData> inventory=new List<PlateData>(), safe=new List<PlateData>();
    public List<string> promos=new List<string>(), garageParts=new List<string>();
    public List<MissionData> missions=new List<MissionData>();
    public int country=0, regionIndex=-1, autoMask=0;
    public bool autoClickOwned=false, autoSellOwned=false, autoSellOn=false, favoritesOwned=false;
    public long lastDailyTicks=0;
}
public class NumberGame : MonoBehaviour {
    const string SaveKey="numbergame_native_v1";
    GameSave s;
    TMP_FontAsset font;
    Canvas canvas; RectTransform body; TMP_Text header, balances, message;
    readonly string[] tabs={"Генерация","Инвентарь","Коллекция","Задания","Гараж","Магазин","Сейф","Статистика"};
    int tab=0, selected=-1;
    readonly string[] countries={"Россия","Казахстан","Беларусь","Украина","США","Польша","Германия"};
    readonly string[] flags={"🇷🇺","🇰🇿","🇧🇾","🇺🇦","🇺🇸","🇵🇱","🇩🇪"};
    readonly string[] rarities={"Обычный","Необычный","Редкий","Эпический","Легендарный"};
    readonly int[] rarityBase={100,500,2500,15000,100000};
    readonly float[] rarityChance={65,25,8,1.8f,.2f};
    readonly string[] types={"Гражданский","Такси","Полиция","Военный","Дипломатический"};
    readonly float[] typeChance={82,10,5,2,1};
    readonly int[] typeMult={1,3,8,12,20};
    readonly string[] regionsRu={"Москва","Санкт-Петербург","Московская область","Татарстан","Краснодарский край","Свердловская область","Новосибирская область","Красноярский край"};
    readonly string[] codesRu={"777","78","50","116","23","66","54","24"};
    readonly string[] lettersRu={"А","В","Е","К","М","Н","О","Р","С","Т","У","Х"};
    readonly string[] latin={"A","B","C","E","H","K","M","O","P","T","X","Y"};
    readonly string[] parts={"Кузов","Капот","Крыша","Передний бампер","Задний бампер","Передняя левая дверь","Передняя правая дверь","Задняя левая дверь","Задняя правая дверь","Левая фара","Правая фара","Крышка багажника","Лобовое стекло","Заднее стекло","Заднее левое колесо","Заднее правое колесо","Переднее левое колесо","Переднее правое колесо","Руль","Сиденье","Двигатель"};
    readonly int[] unlock={0,100,150,200,250,500,1000};
    readonly string[] promos={"WELCOME","NUMBERGAME","MAKAROV","M5F90","777","REVERSE"};
    readonly Dictionary<string,int> promoRub=new Dictionary<string,int>{{"WELCOME",5000},{"NUMBERGAME",10000},{"777",77777}};
    void Awake(){ Application.targetFrameRate=60; Load(); BuildUI(); Render(); }
    void Load(){ try{s=JsonUtility.FromJson<GameSave>(PlayerPrefs.GetString(SaveKey,""));}catch{} if(s==null)s=new GameSave(); if(s.inventory==null)s.inventory=new List<PlateData>(); if(s.safe==null)s.safe=new List<PlateData>(); if(s.missions==null||s.missions.Count==0) NewMissions(); if(s.byRarity==null||s.byRarity.Length!=5)s.byRarity=new int[5]; if(s.byType==null||s.byType.Length!=5)s.byType=new int[5]; }
    void Save(){PlayerPrefs.SetString(SaveKey,JsonUtility.ToJson(s));PlayerPrefs.Save();}
    void BuildUI(){
        var go=new GameObject("NativeCanvas",typeof(Canvas),typeof(CanvasScaler),typeof(GraphicRaycaster)); canvas=go.GetComponent<Canvas>();canvas.renderMode=RenderMode.ScreenSpaceOverlay;
        var scaler=go.GetComponent<CanvasScaler>();scaler.uiScaleMode=CanvasScaler.ScaleMode.ScaleWithScreenSize;scaler.referenceResolution=new Vector2(1080,1920);scaler.matchWidthOrHeight=.5f;
        font=Resources.Load<TMP_FontAsset>("Fonts & Materials/LiberationSans SDF"); if(font==null) font=TMP_Settings.defaultFontAsset;
        var root=Panel(go.transform,"Root",new Color32(9,9,11,255));Stretch(root);
        var top=Panel(root,"Header",new Color32(15,15,18,255));Set(top,0,1,1,1,0,-150,0,0);
        header=Text(top,"NUMBERGAME",34,Color.white,TextAlignmentOptions.Left);Set(header.rectTransform,0,0,1,1,35,0,-170,0);
        balances=Text(top,"500 ₽   •   0 $",26,new Color32(52,211,153,255),TextAlignmentOptions.Right);Set(balances.rectTransform,0,0,1,1,0,0,-30,0);
        var nav=Panel(root,"Navigation",new Color32(20,20,24,255));Set(nav,0,1,1,1,0,-150,0,-270);
        var navGrid=nav.gameObject.AddComponent<GridLayoutGroup>();navGrid.cellSize=new Vector2(250,70);navGrid.spacing=new Vector2(10,8);navGrid.padding=new RectOffset(14,14,12,12);navGrid.constraint=GridLayoutGroup.Constraint.FixedColumnCount;navGrid.constraintCount=4;
        var bodyFrame=Panel(root,"ContentViewport",new Color32(9,9,11,255));Set(bodyFrame,0,0,1,1,20,80,-20,-285);
        bodyFrame.AddComponent<RectMask2D>();
        var scroll=bodyFrame.AddComponent<ScrollRect>();scroll.horizontal=false;scroll.vertical=true;scroll.movementType=ScrollRect.MovementType.Clamped;
        var content=Panel(bodyFrame.transform,"Content",new Color32(9,9,11,0));content.GetComponent<Image>().enabled=false;
        var cr=content.GetComponent<RectTransform>();cr.anchorMin=new Vector2(0,1);cr.anchorMax=new Vector2(1,1);cr.pivot=new Vector2(.5f,1);cr.anchoredPosition=Vector2.zero;cr.sizeDelta=new Vector2(0,0);
        var layout=content.AddComponent<VerticalLayoutGroup>();layout.padding=new RectOffset(0,0,0,20);layout.spacing=14;layout.childControlWidth=true;layout.childControlHeight=true;layout.childForceExpandWidth=true;layout.childForceExpandHeight=false;
        var fitter=content.AddComponent<ContentSizeFitter>();fitter.verticalFit=ContentSizeFitter.FitMode.PreferredSize;
        body=cr;scroll.content=cr;scroll.viewport=bodyFrame.GetComponent<RectTransform>();
        message=Text(root,"",22,new Color32(110,231,183,255),TextAlignmentOptions.Center);Set(message.rectTransform,0,0,1,0,20,12,-20,65);
        for(int i=0;i<tabs.Length;i++){int n=i;var b=Button(nav,tabs[i],()=>{tab=n;Render();},new Color32(39,39,42,255));}
    }
    GameObject Panel(Transform parent,string name,Color c){var g=new GameObject(name,typeof(RectTransform),typeof(Image));g.transform.SetParent(parent,false);g.GetComponent<Image>().color=c;return g;}
    TMP_Text Text(Transform p,string value,int size,Color color,TextAlignmentOptions align){var g=new GameObject("Text",typeof(RectTransform),typeof(TextMeshProUGUI));g.transform.SetParent(p,false);var t=g.GetComponent<TextMeshProUGUI>();t.text=value;t.font=font;t.fontSize=size;t.color=color;t.alignment=align;t.enableWordWrapping=true;return t;}
    Button Button(Transform p,string label,Action action,Color c){var g=Panel(p,"Button",c);var b=g.AddComponent<Button>();b.targetGraphic=g.GetComponent<Image>();b.onClick.AddListener(()=>action());var t=Text(g.transform,label,23,Color.white,TextAlignmentOptions.Center);Stretch(t.rectTransform);var le=g.AddComponent<LayoutElement>();le.preferredHeight=64;return b;}
    void Set(RectTransform r,float ax,float ay,float bx,float by,float l,float b,float rr,float tt){r.anchorMin=new Vector2(ax,ay);r.anchorMax=new Vector2(bx,by);r.offsetMin=new Vector2(l,b);r.offsetMax=new Vector2(rr,tt);}
    void Stretch(RectTransform r){Set(r,0,0,1,1,0,0,0,0);}
    void Stretch(GameObject g){Stretch(g.GetComponent<RectTransform>());}
    void Clear(){foreach(Transform c in body)Destroy(c.gameObject);}
    void Label(string value,int size=26){var t=Text(body,value,size,Color.white,TextAlignmentOptions.Left);var e=t.gameObject.AddComponent<LayoutElement>();e.preferredHeight=size*2.1f;}
    void Card(string title,string detail,Action action=null){var g=Panel(body,title,new Color32(24,24,27,255));var v=g.AddComponent<VerticalLayoutGroup>();v.padding=new RectOffset(18,18,14,14);v.spacing=8;v.childControlHeight=true;v.childForceExpandHeight=false;var e=g.AddComponent<LayoutElement>();e.preferredHeight=action==null?105:145;Text(g.transform,title,25,Color.white,TextAlignmentOptions.Left);if(!string.IsNullOrEmpty(detail))Text(g.transform,detail,19,new Color32(161,161,170,255),TextAlignmentOptions.Left);if(action!=null)Button(g.transform,"Выбрать / действие",action,new Color32(5,150,105,255));}
    void Render(){Clear();balances.text=s.rub.ToString("N0")+" ₽   •   "+s.usd+" $";switch(tab){case 0:GenPage();break;case 1:InventoryPage();break;case 2:CollectionPage();break;case 3:MissionsPage();break;case 4:GaragePage();break;case 5:ShopPage();break;case 6:SafePage();break;case 7:StatsPage();break;}}
    void Notice(string m){message.text=m;}
    int Roll(float[] w){float x=UnityEngine.Random.Range(0,w.Sum());for(int i=0;i<w.Length;i++){x-=w[i];if(x<=0)return i;}return w.Length-1;}
    string Digits(int n){return UnityEngine.Random.Range(0,(int)Mathf.Pow(10,n)).ToString().PadLeft(n,'0');}
    PlateData Generate(){
        int c=s.country;string text="",reg="",rn="";int type=c==0?Roll(typeChance):0;
        if(c==0){int ri=s.regionIndex>=0?s.regionIndex:UnityEngine.Random.Range(0,regionsRu.Length);reg=codesRu[ri];rn=regionsRu[ri];text=lettersRu[UnityEngine.Random.Range(0,lettersRu.Length)]+Digits(3)+lettersRu[UnityEngine.Random.Range(0,lettersRu.Length)]+lettersRu[UnityEngine.Random.Range(0,lettersRu.Length)];}
        else {int ri=s.regionIndex>=0?s.regionIndex:UnityEngine.Random.Range(0,5);string[] regs={"01","BY","AA","CA","WA","B"};reg=regs[c-1];rn=countries[c]+" · "+(ri+1);string a=latin[UnityEngine.Random.Range(0,latin.Length)],b=latin[UnityEngine.Random.Range(0,latin.Length)],d=latin[UnityEngine.Random.Range(0,latin.Length)];switch(c){case 1:text=Digits(3)+" "+a+b+d;break;case 2:text=a+Digits(4)+b+d;break;case 3:text=a+b+Digits(4)+d+latin[UnityEngine.Random.Range(0,latin.Length)];break;case 4:text=a+b+d+"-"+Digits(4);break;case 5:text="WA "+Digits(5);break;case 6:text="B-"+a+b+" "+Digits(4);break;}}
        int rarity=Roll(rarityChance);float countryMult=new float[]{1,2,2.5f,3,4,5,6}[c];int price=Mathf.RoundToInt(rarityBase[rarity]*countryMult*typeMult[type]*UnityEngine.Random.Range(.9f,1.15f));
        var p=new PlateData{ id=Guid.NewGuid().ToString(),text=text,region=reg,regionName=rn,country=c,type=type,rarity=rarity,price=price};
        if(text.Contains("777"))price+=10000;p.price=price;return p;
    }
    int Cost(){return Mathf.RoundToInt(50+Mathf.Pow(s.totalRolls,1.22f)/6);}
    void GenPage(){
        Label("Генератор номерных знаков");
        for(int i=0;i<countries.Length;i++){int n=i;bool locked=i>0&&s.totalRolls<unlock[i];Card(flags[i]+"  "+countries[i],locked?"Открывается после "+unlock[i]+" генераций":"Нажми, чтобы выбрать страну",()=>{if(!locked){s.country=n;s.regionIndex=-1;Save();Render();}});}
        Card("Выбранная страна",countries[s.country]+" · регион: "+(s.regionIndex<0?"случайный":(s.country==0?regionsRu[Mathf.Min(s.regionIndex,regionsRu.Length-1)]:"выбран"))+" · стоимость генерации "+Cost()+" ₽");
        Button(body,"Сгенерировать номер",()=>{int cost=Cost();if(s.rub<cost){Notice("Недостаточно рублей");return;}s.rub-=cost;s.totalRolls++;var p=Generate();if(s.autoSellOn&&s.autoSellOwned){s.rub+=p.price/2;s.totalSold++;}else s.inventory.Insert(0,p);if(s.byRarity.Length==5)s.byRarity[p.rarity]++;if(s.byType.Length==5)s.byType[p.type]++;Save();Notice("Получен номер: "+p.text+" · "+rarities[p.rarity]+" · "+p.price+" ₽");Render();},new Color32(5,150,105,255));
        Label("Редкости: обычный 65% · необычный 25% · редкий 8% · эпический 1,8% · легендарный 0,2%",19);
        Label("Типы российских знаков: гражданский, такси, полиция, военный, дипломатический",19);
    }
    string PlateLine(PlateData p)=>flags[p.country]+"  "+p.text+"  "+p.region+"  |  "+rarities[p.rarity]+" · "+types[p.type]+" · "+p.price.ToString("N0")+" ₽";
    void InventoryPage(){Label("Инвентарь · "+s.inventory.Count+" шт.");if(s.inventory.Count==0)Card("Пока пусто","Сгенерируй первый номер.");foreach(var p in s.inventory.ToArray())Card(PlateLine(p),p.fav?"★ Избранное":"Нажми действие, чтобы продать или добавить в избранное",()=>{selected=s.inventory.IndexOf(p);if(selected>=0){var q=s.inventory[selected];q.fav=!q.fav;Save();Render();}});Button(body,"Продать все номера (50% стоимости)",()=>{int sum=s.inventory.Where(x=>!x.fav).Sum(x=>x.price/2);int count=s.inventory.RemoveAll(x=>!x.fav);s.rub+=sum;s.totalSold+=count;s.manualSells+=count;Save();Notice("Продано "+count+" · получено "+sum+" ₽");Render();},new Color32(5,150,105,255));}
    void CollectionPage(){Label("Коллекция стран и редкостей");for(int c=0;c<countries.Length;c++){int cc=c;int count=s.inventory.Count(x=>x.country==cc);Card(flags[c]+" "+countries[c],$"Собрано знаков: {count} · всего генераций: {s.totalRolls}");}for(int r=0;r<5;r++){int rr=r;Card(rarities[r],$"Получено: {s.byRarity[r]}");}}
    void NewMissions(){s.missions=new List<MissionData>();for(int i=0;i<3;i++)s.missions.Add(new MissionData{kind=i,target=i==0?10:i==1?1:3});}
    void MissionsPage(){Label("Ежедневные задания");string[] desc={"Сгенерируй 10 номерных знаков","Найди номер редкости «Редкий» или выше","Продай вручную 3 номера"};for(int i=0;i<s.missions.Count;i++){int n=i;var m=s.missions[i];Card(desc[Mathf.Min(m.kind,2)],$"Прогресс: {m.progress}/{m.target} · награда: {(i==0?"1 $":(i==1?"5 000 ₽":"10 000 ₽"))}",()=>{if(m.progress>=m.target&&!m.claimed){m.claimed=true;if(i==0)s.usd++;else s.rub+=i==1?5000:10000;Save();Render();}else Notice("Задание ещё не выполнено");});}if(s.missions.All(x=>x.claimed))Card("Бонус дня","Все задания выполнены!");}
    void GaragePage(){Label("Гараж · BMW M5 F90");Label("Собери 21 деталь, выполняя задания и открывая награды.");for(int i=0;i<parts.Length;i++){int n=i;bool owned=s.garageParts.Contains(parts[i]);Card((owned?"✓ ":"🔒 ")+parts[i],owned?"Деталь получена":"Награда за прогресс и события",()=>{if(!owned)Notice("Детали выдаются за игровые достижения.");});}}
    void ShopPage(){Label("Магазин улучшений");Card("Автокликер · 100 ₽","Автоматическая генерация каждые несколько секунд",()=>Buy(100,()=>{s.autoClickOwned=true;}));Card("Автопродажа · 50 ₽","Автоматически продавать новые номера за половину цены",()=>Buy(50,()=>{s.autoSellOwned=true;s.autoSellOn=true;}));Card("Избранное · 25 ₽","Защита отмеченных номеров от массовой продажи",()=>Buy(25,()=>{s.favoritesOwned=true;}));}
    void Buy(int price,Action a){if(s.rub<price){Notice("Недостаточно рублей");return;}s.rub-=price;a();Save();Render();}
    void SafePage(){Label("Сейф · "+s.safe.Count+"/"+s.safeCapacity);foreach(var p in s.safe.ToArray())Card(PlateLine(p),"Хранится в сейфе");Button(body,"Переместить первый номер в сейф",()=>{if(s.inventory.Count==0||s.safe.Count>=s.safeCapacity){Notice("Нет номера или сейф заполнен");return;}s.safe.Add(s.inventory[0]);s.inventory.RemoveAt(0);Save();Render();},new Color32(5,150,105,255));Button(body,"Вернуть все номера из сейфа",()=>{s.inventory.AddRange(s.safe);s.safe.Clear();Save();Render();},new Color32(63,63,70,255));}
    void StatsPage(){Label("Статистика");Card("Всего генераций",s.totalRolls.ToString("N0"));Card("Продано номеров",s.totalSold.ToString("N0"));Card("Ручные продажи",s.manualSells.ToString("N0"));Card("Номеров в инвентаре",s.inventory.Count.ToString());for(int i=0;i<5;i++)Card(rarities[i],s.byRarity[i].ToString("N0"));for(int i=0;i<5;i++)Card(types[i],s.byType[i].ToString("N0"));}
    void Update(){if(s!=null&&s.autoClickOwned&&Time.frameCount%300==0){int cost=Cost();if(s.rub>=cost){s.rub-=cost;s.totalRolls++;var p=Generate();s.inventory.Add(p);Save();if(tab==0)Render();}}}
    public void ResetProgress(){PlayerPrefs.DeleteKey(SaveKey);s=new GameSave();NewMissions();Save();Render();}
}
