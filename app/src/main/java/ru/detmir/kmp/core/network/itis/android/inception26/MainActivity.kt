package ru.detmir.kmp.core.network.itis.android.inception26

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.delay
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.detmir.kmp.core.network.itis.android.inception26.ui.theme.Itisandroidinception26Theme
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { Itisandroidinception26Theme { ShopApp(this) } }
    }
}

private data class Product(val id: Int, val name: String, val price: Int, val emoji: String, val description: String, val color: Color)
private enum class Tab { CATALOG, CART, PURCHASES }
private val rubles = NumberFormat.getCurrencyInstance(Locale("ru", "RU"))
private val products = listOf(
    Product(1,"Беспроводные наушники",4290,"🎧","Лёгкие наушники с чистым звуком и зарядным кейсом.",Color(0xFFE2D7FF)), Product(2,"Умная лампа",1590,"💡","Меняйте яркость и цвет света одним касанием.",Color(0xFFFFE7AA)),
    Product(3,"Клавиатура механическая",5390,"⌨️","Компактная клавиатура с приятным ходом клавиш.",Color(0xFFCBE8FF)), Product(4,"Термокружка",1290,"☕","Сохраняет напиток горячим до шести часов.",Color(0xFFFFD8C8)),
    Product(5,"Портативная колонка",3490,"🔊","Громкий звук, защита от брызг и 12 часов работы.",Color(0xFFD8F4E2)), Product(6,"Настольная игра",2190,"🎲","Игра для уютного вечера с друзьями.",Color(0xFFF9D7E6)),
    Product(7,"Рюкзак городской",4590,"🎒","Вместительный рюкзак для учёбы и прогулок.",Color(0xFFD9D2C7)), Product(8,"Фитнес-браслет",2990,"⌚","Шаги, сон, пульс и уведомления на запястье.",Color(0xFFD6E5FF)),
    Product(9,"Фотокамера instant",7990,"📷","Моментальные фотографии для ваших воспоминаний.",Color(0xFFFFE2D6)), Product(10,"Скетчбук",690,"📓","Плотная бумага и твёрдая обложка.",Color(0xFFFFF1C7)),
    Product(11,"Игровая мышь",2390,"🖱️","Точный сенсор и удобная эргономичная форма.",Color(0xFFDDE0FF)), Product(12,"Мини-вентилятор",990,"🌀","Компактный помощник в жаркие дни.",Color(0xFFD4F0F5)),
    Product(13,"Повербанк",2690,"🔋","Быстрая зарядка смартфона в дороге.",Color(0xFFDEE4E8)), Product(14,"Плед мягкий",1990,"🧶","Тёплый плед для дома и пикника.",Color(0xFFF5D9C9)),
    Product(15,"Бутылка для воды",790,"🥤","Герметичная бутылка объёмом 700 мл.",Color(0xFFD6F3E8)), Product(16,"Пазл 1000 деталей",1190,"🧩","Красочный пазл для спокойного вечера.",Color(0xFFE9D9FF)),
    Product(17,"Микрофон USB",3690,"🎙️","Подходит для созвонов, стримов и подкастов.",Color(0xFFFFD9D9)), Product(18,"Ночник",1390,"🌙","Мягкий свет с автоматическим таймером.",Color(0xFFE3DEFF)),
    Product(19,"Коврик для мыши",890,"🟦","Большой коврик с нескользящей основой.",Color(0xFFCFE6FF)), Product(20,"Набор маркеров",1090,"🖍️","24 ярких цвета для заметок и рисунков.",Color(0xFFFFE0BB)),
    Product(21,"Зонт складной",1790,"☂️","Компактный зонт с защитой от ветра.",Color(0xFFDAE4F8)), Product(22,"Подставка для ноутбука",2490,"💻","Регулируемый угол для удобной работы.",Color(0xFFE4E4E4)),
    Product(23,"Свеча ароматическая",990,"🕯️","Нежный аромат ванили для уютной атмосферы.",Color(0xFFFFE9CF)), Product(24,"Чехол для телефона",790,"📱","Прочный матовый чехол с защитой камеры.",Color(0xFFDDE5FF)),
    Product(25,"Подарочная карта",1500,"🎁","Подарок, который можно выбрать самому.",Color(0xFFFFD8E9))
)

private class ShopStore(context: Context) {
    private val prefs = context.getSharedPreferences("customer_shop", Context.MODE_PRIVATE)
    var cart by mutableStateOf(readMap("cart")); private set
    var purchases by mutableStateOf(readMap("purchases")); private set
    var stock by mutableStateOf(readMap("stock").ifEmpty { products.associate { it.id to (2 + (it.id * 7) % 6) } }); private set
    init { save() }
    private fun readMap(key: String) = prefs.getString(key, "")!!.split(",").mapNotNull { part -> part.split(":").takeIf { it.size == 2 }?.let { it[0].toIntOrNull()?.let { id -> it[1].toIntOrNull()?.let { count -> id to count } } } }.toMap()
    private fun save() { prefs.edit().putString("cart", encode(cart)).putString("purchases", encode(purchases)).putString("stock", encode(stock)).apply() }
    private fun encode(map: Map<Int,Int>) = map.filterValues { it > 0 }.entries.joinToString(",") { "${it.key}:${it.value}" }
    fun available(product: Product) = (stock[product.id] ?: 0) - (cart[product.id] ?: 0)
    fun add(product: Product): Boolean { if (available(product) <= 0) return false; cart = cart + (product.id to ((cart[product.id] ?: 0) + 1)); save(); return true }
    fun remove(product: Product) { val next = (cart[product.id] ?: 0) - 1; cart = if (next <= 0) cart - product.id else cart + (product.id to next); save() }
    fun checkout() { cart.forEach { (id, count) -> stock = stock + (id to ((stock[id] ?: 0) - count)); purchases = purchases + (id to ((purchases[id] ?: 0) + count)) }; cart = emptyMap(); save() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun ShopApp(context: Context) {
    val store = remember { ShopStore(context) }
    val navController = rememberNavController()
    val destination = navController.currentBackStackEntryAsState().value?.destination?.route
    val currentTab = when (destination) { "cart" -> Tab.CART; "purchases" -> Tab.PURCHASES; else -> Tab.CATALOG }
    fun openTab(route: String) = navController.navigate(route) { launchSingleTop = true; popUpTo("catalog") { saveState = true }; restoreState = true }
    Scaffold(bottomBar = {
        if (destination != "details/{productId}") NavigationBar {
            NavItem(Tab.CATALOG, currentTab, stringResource(R.string.catalog), Icons.Default.Storefront) { openTab("catalog") }
            NavItem(Tab.CART, currentTab, stringResource(R.string.cart), Icons.Default.ShoppingCart) { openTab("cart") }
            NavItem(Tab.PURCHASES, currentTab, stringResource(R.string.purchases), Icons.Default.Inventory2) { openTab("purchases") }
        }
    }) { padding ->
        NavHost(navController, startDestination = "catalog", modifier = Modifier.padding(padding)) {
            composable("catalog") { CatalogScreen(store) { navController.navigate("details/${it.id}") } }
            composable("cart") { CartScreen(store) }
            composable("purchases") { PurchasesScreen(store) }
            composable("details/{productId}", arguments = listOf(navArgument("productId") { type = NavType.IntType })) { entry ->
                val id = entry.arguments?.getInt("productId") ?: return@composable
                ProductScreen(products.first { it.id == id }, store) { navController.popBackStack() }
            }
        }
    }
}
@Composable private fun RowScope.NavItem(item: Tab, selected: Tab, text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, click: (Tab)->Unit) { NavigationBarItem(selected = selected == item, onClick = { click(item) }, icon = { Icon(icon, text) }, label = { Text(text) }) }
@Composable private fun CatalogScreen(store: ShopStore, open: (Product)->Unit) = Column(Modifier.fillMaxSize()) {
    Text("Лавка", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(20.dp,20.dp,20.dp,4.dp)); Text("25 находок для дома и работы", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal=20.dp))
    LazyColumn(contentPadding=PaddingValues(16.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) { items(products, key={it.id}) { ProductCard(it, store.available(it), { open(it) }) { store.add(it) } } }
}
@Composable private fun ProductCard(p: Product, available: Int, open: ()->Unit, add:()->Unit) { Card(Modifier.fillMaxWidth().clickable { open() }) { Row(Modifier.padding(12.dp), verticalAlignment=Alignment.CenterVertically) { ProductImage(p, 82); Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text(p.name, fontWeight=FontWeight.Bold, maxLines=2, overflow=TextOverflow.Ellipsis); Spacer(Modifier.height(6.dp)); Text(rubles.format(p.price), color=MaterialTheme.colorScheme.primary, fontWeight=FontWeight.Bold); Text(if(available>0) "В наличии: $available" else "Нет в наличии", color=if(available>0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error, style=MaterialTheme.typography.bodySmall) }; FilledTonalButton(onClick=add, enabled=available>0, contentPadding=PaddingValues(10.dp)) { Icon(Icons.Default.AddShoppingCart,"Добавить") } } } }
@Composable private fun ProductImage(p: Product, size: Int) = Box(Modifier.size(size.dp).background(p.color,RoundedCornerShape(18.dp)), contentAlignment=Alignment.Center) { Text(p.emoji, fontSize=(size*.43).sp) }
@OptIn(ExperimentalMaterial3Api::class) @Composable private fun ProductScreen(p: Product, store: ShopStore, back:()->Unit) { val available=store.available(p); Column(Modifier.fillMaxSize()) { TopAppBar(title={Text("Карточка товара")}, navigationIcon={IconButton(back){Icon(Icons.Default.ArrowBack,"Назад")}}); Column(Modifier.padding(20.dp), verticalArrangement=Arrangement.spacedBy(14.dp)) { Box(Modifier.fillMaxWidth().height(245.dp).background(p.color,RoundedCornerShape(28.dp)), contentAlignment=Alignment.Center){Text(p.emoji,fontSize=110.sp)}; Text(p.name,style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold); Text(rubles.format(p.price),style=MaterialTheme.typography.titleLarge,color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold); Text(p.description,style=MaterialTheme.typography.bodyLarge); Text(if(available>0) "В наличии: $available шт." else "Нет в наличии",color=if(available>0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,fontWeight=FontWeight.SemiBold); Button(onClick={store.add(p)},enabled=available>0,modifier=Modifier.fillMaxWidth()){Icon(Icons.Default.AddShoppingCart,null); Spacer(Modifier.width(8.dp)); Text("Добавить в корзину")} } } }
@Composable
private fun CartScreen(store: ShopStore) {
    val cartProducts: List<Product> = store.cart.keys.mapNotNull { id -> products.find { it.id == id } }
    var undoProduct by remember { mutableStateOf<Product?>(null) }
    var purchaseComplete by remember { mutableStateOf(false) }
    LaunchedEffect(undoProduct) { if (undoProduct != null) { delay(5_000); undoProduct = null } }
    Column(Modifier.fillMaxSize()) {
        Text("Корзина", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(20.dp))
        if (cartProducts.isEmpty()) {
            Empty("Корзина пока пуста", "Добавьте товары из каталога")
        } else {
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(cartProducts, key = { product: Product -> product.id }) { product ->
                    CartItem(product, store.cart[product.id] ?: 0) { store.remove(product); undoProduct = product }
                }
            }
            undoProduct?.let { product ->
                Card(Modifier.padding(16.dp).fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${product.name} удалён", Modifier.weight(1f), maxLines = 1)
                        TextButton(onClick = { store.add(product); undoProduct = null }) { Text("Вернуть") }
                    }
                }
            }
            Button(onClick = { store.checkout(); purchaseComplete = true }, modifier = Modifier.padding(16.dp).fillMaxWidth()) { Text("Оплатить") }
        }
    }
    if (purchaseComplete) AlertDialog(onDismissRequest = { purchaseComplete = false }, title = { Text("Покупка оформлена") }, text = { Text("Товары добавлены в раздел «Покупки».") }, confirmButton = { TextButton(onClick = { purchaseComplete = false }) { Text("Готово") } })
}
@Composable private fun CartItem(p:Product,count:Int,remove:()->Unit)=Card(Modifier.fillMaxWidth()){Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically){ProductImage(p,58);Spacer(Modifier.width(10.dp));Column(Modifier.weight(1f)){Text(p.name,fontWeight=FontWeight.SemiBold,maxLines=1,overflow=TextOverflow.Ellipsis);Text("$count шт. • ${rubles.format(p.price*count)}",color=MaterialTheme.colorScheme.onSurfaceVariant)};IconButton(remove){Icon(Icons.Default.Delete,"Удалить")}}}
@Composable
private fun PurchasesScreen(store: ShopStore) {
    val boughtProducts: List<Product> = store.purchases.keys.mapNotNull { id -> products.find { it.id == id } }
    Column(Modifier.fillMaxSize()) {
        Text("Покупки", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(20.dp))
        if (boughtProducts.isEmpty()) {
            Empty("Покупок пока нет", "Здесь появятся оплаченные товары")
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(items = boughtProducts, key = { product: Product -> product.id }) { product ->
                    PurchaseItem(product, store.purchases[product.id] ?: 0)
                }
            }
        }
    }
}
@Composable private fun PurchaseItem(p:Product,count:Int)=Card(Modifier.fillMaxWidth()){Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically){ProductImage(p,58);Spacer(Modifier.width(10.dp));Column(Modifier.weight(1f)){Text(p.name,fontWeight=FontWeight.SemiBold,maxLines=1,overflow=TextOverflow.Ellipsis);Text("$count шт. • ${rubles.format(p.price*count)}",color=MaterialTheme.colorScheme.onSurfaceVariant)};Icon(Icons.Default.CheckCircle,"Куплено",tint=MaterialTheme.colorScheme.primary)}}
@Composable private fun Empty(title:String,subtitle:String)=Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Column(horizontalAlignment=Alignment.CenterHorizontally){Text("🛍️",fontSize=54.sp);Text(title,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold);Text(subtitle,color=MaterialTheme.colorScheme.onSurfaceVariant)}}
