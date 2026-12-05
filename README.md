# 111 Hotel

Android app (Java + XML) for Android Application Development – Assignments 2 and 3.
Reg No: 24108111

A simple fast-food ordering style app inspired by restaurant apps.

---

## Assignment 3 – New Features

| Requirement | Where it is implemented |
|---|---|
| **Custom adapter** | `FoodAdapter.java` (`RecyclerView.Adapter`) shows food cards in a 2-column grid on the Food Menu screen (`item_food.xml`) |
| **Default adapter** | `CartActivity.java` uses `ArrayAdapter` with `android.R.layout.simple_list_item_1` in a `ListView` |
| **Internal data source** | SQLite database `hotel111.db` (`DatabaseHelper.java`) with `foods` and `cart` tables |
| **External data source** | `app/src/main/assets/foods.json`, read and parsed with `JSONArray` on first run, then saved into SQLite |
| **Options menu** | Home (My Cart, Settings, Help, Logout), Food Menu (Cart icon, sort by price), Cart (Add more food, Clear cart) |
| **Context menu** | Long-press an item in My Cart: Increase / Decrease quantity, Delete (`cart_context.xml`) |
| **Popup menu** | ⋮ button on every food card: Add to cart, View details, Share (`food_popup.xml`) |
| **Tab navigation** | `TabLayout` on the Food Menu: Buckets, Burgers, Snacks, Drinks |
| **Navigation drawer** | `DrawerLayout` + `NavigationView` on Home (hamburger icon): Home, Food Menu, My Cart / Orders, Deals, Profile, Settings, Logout |
| **Bottom navigation** | `BottomNavigationView` on Home: Home, Menu, Deals, Profile |

### Data flow
```
assets/foods.json  --(first run)-->  SQLite "foods" table  -->  FoodAdapter  -->  RecyclerView (tabs filter by category)
                                                   Add to cart  -->  SQLite "cart" table  -->  ArrayAdapter  -->  ListView (My Cart)
```

### New files
- Java: `DatabaseHelper`, `Food`, `CartItem`, `FoodAdapter`, `MenuActivity`, `CartActivity`
- Layouts: `activity_menu.xml`, `item_food.xml`, `activity_cart.xml` (and `activity_home.xml` updated with drawer, toolbar and bottom nav)
- Menus (`res/menu/`): `bottom_nav_menu`, `drawer_menu`, `home_options`, `menu_food_options`, `food_popup`, `cart_context`, `cart_options`
- Data: `assets/foods.json`

---

## Screens

- **Splash** – shows the 111 logo and app name, opens Login after 2 seconds.
- **Login** – email + password with validation. Links to Register and Forgot Password.
- **Register** – name, email, password, confirm password with validation.
- **Forgot Password / Reset Password** – simulated recovery flow with validation.
- **Home** – toolbar with drawer and options menu, banner, category cards, bottom navigation.
- **Food Menu** – category tabs, food grid from SQLite, popup menu per item, sort options.
- **My Cart** – cart list from SQLite, context menu per item, total and Place Order.
- **Profile** – shows user name and email, Logout button.

Default login: `admin@111.com` / `123456` (or register a new account). Login data is saved with SharedPreferences, food and cart data with SQLite. No backend.

## Navigation Flow
```
Splash -> Login -> Home
          Login -> Register -> Login
          Login -> Forgot Password -> Reset Password -> Login

Home --(category card / bottom nav "Menu" / drawer "Food Menu")--> Food Menu (tabs)
Home --(drawer "My Cart / Orders" / options "My Cart")-----------> My Cart
Food Menu --(cart icon)--> My Cart --(options "Add more food")--> Food Menu
Home --(bottom nav / drawer / card "Profile")--> Profile
Home / Profile --(Logout)--> Login
```

## Technical Points
- Resources: `values/strings.xml`, `values/colors.xml` and `values-night/colors.xml` for dark mode.
- Layouts: LinearLayout, GridLayout, ConstraintLayout, DrawerLayout, RecyclerView, ListView.
- Material Components: MaterialToolbar, BottomNavigationView, NavigationView, TabLayout.
- Explicit Intents (with extras) for navigation, implicit Intent (`ACTION_SEND`) for Share.

## Install the APK
A ready-to-install debug build is in [`apk/111Hotel-Assignment3.apk`](apk/111Hotel-Assignment3.apk).
Download it on an Android phone, open it and allow "Install unknown apps" when asked.
