package com.kantus.kantusbackend.config;

import com.kantus.kantusbackend.category.entity.Category;
import com.kantus.kantusbackend.category.repository.CategoryRepository;
import com.kantus.kantusbackend.categoryInventory.entity.CategoryInventory;
import com.kantus.kantusbackend.categoryInventory.repository.CategoryInventoryRepository;
import com.kantus.kantusbackend.person.entity.Person;
import com.kantus.kantusbackend.person.repository.PersonRepository;
import com.kantus.kantusbackend.product.entity.Product;
import com.kantus.kantusbackend.product.repository.ProductRepository;
import com.kantus.kantusbackend.productInventory.entity.ProductInventory;
import com.kantus.kantusbackend.productInventory.repository.ProductInventoryRepository;
import com.kantus.kantusbackend.recipe.entity.RecipeItem;
import com.kantus.kantusbackend.recipe.repository.RecipeItemRepository;
import com.kantus.kantusbackend.supplier.entity.Supplier;
import com.kantus.kantusbackend.supplier.repository.SupplierRepository;
import com.kantus.kantusbackend.user.entity.User;
import com.kantus.kantusbackend.user.enums.UserRole;
import com.kantus.kantusbackend.user.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PersonRepository personRepository;
    private final PasswordEncoder passwordEncoder;
    private final SupplierRepository supplierRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CategoryInventoryRepository categoryInventoryRepository;
    private final ProductInventoryRepository productInventoryRepository;
    private final RecipeItemRepository recipeItemRepository;

    public DataInitializer(UserRepository userRepository,
                           PersonRepository personRepository,
                           PasswordEncoder passwordEncoder,
                           SupplierRepository supplierRepository,
                           CategoryRepository categoryRepository,
                           ProductRepository productRepository,
                           CategoryInventoryRepository categoryInventoryRepository,
                           ProductInventoryRepository productInventoryRepository,
                           RecipeItemRepository recipeItemRepository) {
        this.userRepository = userRepository;
        this.personRepository = personRepository;
        this.passwordEncoder = passwordEncoder;
        this.supplierRepository = supplierRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.categoryInventoryRepository = categoryInventoryRepository;
        this.productInventoryRepository = productInventoryRepository;
        this.recipeItemRepository = recipeItemRepository;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        Map<String, Supplier>          suppliers  = seedSuppliers();
        Map<String, CategoryInventory> invCats    = seedInventoryCategories();
        Map<String, ProductInventory>  ingredients = seedIngredients(suppliers, invCats);
        Map<String, Category>          menuCats   = seedMenuCategories();
        Map<String, Product>           products   = seedMenuProducts(menuCats);
        seedRecipes(products, ingredients);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // USUARIOS
    // ══════════════════════════════════════════════════════════════════════════
    private void seedUsers() {
        createUser("Admin",       "Kantus",    "00000001", "admin@gmail.com",       "123456", UserRole.ADMIN);
        createUser("Mozo",        "Prueba",    "00000002", "mozo@gmail.com",         "123456", UserRole.MOZO);
        createUser("Cajero",      "Prueba",    "00000003", "cajero@gmail.com",       "123456", UserRole.CAJERO);
        createUser("Cocinero",    "Prueba",    "00000004", "cocina@gmail.com",       "123456", UserRole.COCINERO);
        createUser("Repartidor",  "Prueba",    "00000005", "repartidor@gmail.com",   "123456", UserRole.DELIVERY);
        System.out.println("  [SEED] Usuarios creados.");
    }

    private void createUser(String name, String lastname, String doc,
                             String email, String password, UserRole role) {
        if (userRepository.findByEmail(email).isPresent()) return;
        Person p = new Person();
        p.setName(name); p.setLastname(lastname);
        p.setDocumentType("DNI"); p.setDocumentNumber(doc); p.setStatus(true);
        p = personRepository.save(p);
        User u = new User();
        u.setEmail(email); u.setPassword(passwordEncoder.encode(password));
        u.setRole(role); u.setPerson(p); u.setStatus(true);
        userRepository.save(u);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // PROVEEDORES
    // ══════════════════════════════════════════════════════════════════════════
    private Map<String, Supplier> seedSuppliers() {
        Map<String, Supplier> map = new HashMap<>();
        map.put("avicola",      supplier("Avícola San Fernando",      "20100017491", "Carlos Quispe",   "ventas@sanfernando.com.pe",  "01-611-3000"));
        map.put("distribuidora",supplier("Distribuidora El Sol",      "20512345678", "María Flores",    "compras@distribsol.com",     "999-123-456"));
        map.put("insumos",      supplier("Insumos del Chef SAC",      "20601234567", "Roberto Díaz",    "pedidos@insumoschef.com",    "998-765-432"));
        map.put("bebidas",      supplier("Bebidas Inka EIRL",         "20523456789", "Lucía Vargas",    "ventas@bebidasinka.com",     "997-654-321"));
        map.put("combustibles", supplier("Carbones del Norte SAC",    "20534567890", "Jorge Sánchez",   "ventas@carbonesnorte.com",   "996-543-210"));
        map.put("descartables", supplier("Descartables Perú SAC",     "20545678901", "Ana Torres",      "ventas@descartablesperu.com","995-432-109"));
        System.out.println("  [SEED] Proveedores creados.");
        return map;
    }

    private Supplier supplier(String name, String ruc, String contact, String email, String phone) {
        if (supplierRepository.existsByRuc(ruc)) {
            return supplierRepository.findAll().stream()
                    .filter(s -> s.getRuc().equals(ruc)).findFirst().orElseThrow();
        }
        Supplier s = new Supplier();
        s.setName(name); s.setRuc(ruc); s.setContact(contact);
        s.setEmail(email); s.setPhone(phone); s.setStatus(true);
        return supplierRepository.save(s);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // CATEGORÍAS DE INVENTARIO
    // ══════════════════════════════════════════════════════════════════════════
    private Map<String, CategoryInventory> seedInventoryCategories() {
        if (categoryInventoryRepository.count() > 0) {
            Map<String, CategoryInventory> existing = new HashMap<>();
            categoryInventoryRepository.findAll().forEach(c -> existing.put(c.getName(), c));
            return existing;
        }
        Map<String, CategoryInventory> map = new HashMap<>();
        map.put("Carnes y Aves",       invCat("Carnes y Aves",       "Pollos, carnes y derivados"));
        map.put("Tubérculos",           invCat("Tubérculos",           "Papas, camote y similares"));
        map.put("Aceites y Grasas",     invCat("Aceites y Grasas",    "Aceites vegetales, manteca"));
        map.put("Verduras y Ensaladas", invCat("Verduras y Ensaladas","Lechuga, tomate, cebolla, etc."));
        map.put("Condimentos y Salsas", invCat("Condimentos y Salsas","Sal, especias, aderezos, cremas"));
        map.put("Bebidas",              invCat("Bebidas",              "Gaseosas, agua, jugos"));
        map.put("Descartables",         invCat("Descartables",         "Envases, bolsas, servilletas"));
        map.put("Combustibles",         invCat("Combustibles",         "Carbón, leña, gas"));
        System.out.println("  [SEED] Categorías de inventario creadas.");
        return map;
    }

    private CategoryInventory invCat(String name, String desc) {
        CategoryInventory c = new CategoryInventory();
        c.setName(name); c.setDescription(desc); c.setStatus(true);
        return categoryInventoryRepository.save(c);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // INGREDIENTES / INSUMOS
    // ══════════════════════════════════════════════════════════════════════════
    private Map<String, ProductInventory> seedIngredients(Map<String, Supplier> sp,
                                                           Map<String, CategoryInventory> cat) {
        if (productInventoryRepository.count() > 0) {
            Map<String, ProductInventory> existing = new HashMap<>();
            productInventoryRepository.findAll().forEach(p -> existing.put(p.getName(), p));
            return existing;
        }

        LocalDate today = LocalDate.now();
        Map<String, ProductInventory> map = new HashMap<>();

        // ── Carnes y Aves ──────────────────────────────────────────────────
        map.put("Pollo entero (crudo)",   ing("Pollo entero (crudo)",   cat.get("Carnes y Aves"),       "kg",      50,   10,  null,                   sp.get("avicola")));
        map.put("Pollo trozado (crudo)",  ing("Pollo trozado (crudo)",  cat.get("Carnes y Aves"),       "kg",      30,    8,  null,                   sp.get("avicola")));
        map.put("Corazón de res",         ing("Corazón de res",         cat.get("Carnes y Aves"),       "kg",       5,    1,  null,                   sp.get("avicola")));

        // ── Tubérculos ─────────────────────────────────────────────────────
        map.put("Papa amarilla",          ing("Papa amarilla",          cat.get("Tubérculos"),          "kg",      80,   15,  null,                   sp.get("distribuidora")));
        map.put("Papa blanca",            ing("Papa blanca",            cat.get("Tubérculos"),          "kg",      40,   10,  null,                   sp.get("distribuidora")));
        map.put("Camote",                 ing("Camote",                 cat.get("Tubérculos"),          "kg",      10,    3,  null,                   sp.get("distribuidora")));
        map.put("Yuca",                   ing("Yuca",                   cat.get("Tubérculos"),          "kg",      10,    3,  null,                   sp.get("distribuidora")));

        // ── Aceites y Grasas ───────────────────────────────────────────────
        map.put("Aceite vegetal",         ing("Aceite vegetal",         cat.get("Aceites y Grasas"),    "litros",  20,    5,  null,                   sp.get("insumos")));
        map.put("Manteca vegetal",        ing("Manteca vegetal",        cat.get("Aceites y Grasas"),    "kg",       5,    1,  null,                   sp.get("insumos")));

        // ── Verduras y Ensaladas ───────────────────────────────────────────
        map.put("Lechuga",                ing("Lechuga",                cat.get("Verduras y Ensaladas"),"kg",       5,    1,  null,                   sp.get("distribuidora")));
        map.put("Tomate",                 ing("Tomate",                 cat.get("Verduras y Ensaladas"),"kg",       5,    1,  null,                   sp.get("distribuidora")));
        map.put("Cebolla roja",           ing("Cebolla roja",           cat.get("Verduras y Ensaladas"),"kg",       5,    1,  null,                   sp.get("distribuidora")));
        // ⚠ VENCIDO: limón
        map.put("Limón",                  ing("Limón",                  cat.get("Verduras y Ensaladas"),"unidad", 100,   20,  today.minusDays(3),     sp.get("distribuidora")));
        // ⚠ BAJO STOCK: ají amarillo (1 de 5)
        map.put("Ají amarillo",           ing("Ají amarillo",           cat.get("Verduras y Ensaladas"),"unidad",   1,    5,  null,                   sp.get("distribuidora")));

        // ── Condimentos y Salsas ───────────────────────────────────────────
        map.put("Sal",                    ing("Sal",                    cat.get("Condimentos y Salsas"),"kg",      10,    2,  null,                   sp.get("insumos")));
        map.put("Condimento para pollo",  ing("Condimento para pollo",  cat.get("Condimentos y Salsas"),"kg",       5,    1,  null,                   sp.get("insumos")));
        // ⚠ VENCIDO: ajo molido
        map.put("Ajo molido",             ing("Ajo molido",             cat.get("Condimentos y Salsas"),"kg",       2,  0.5,  today.minusDays(5),     sp.get("insumos")));
        // ⚠ BAJO STOCK: orégano (0.05 de 0.2)
        map.put("Orégano",                ing("Orégano",                cat.get("Condimentos y Salsas"),"kg",    0.05,  0.2,  null,                   sp.get("insumos")));
        // ⚠ VENCIDO: comino
        map.put("Comino",                 ing("Comino",                 cat.get("Condimentos y Salsas"),"kg",    0.05,  0.2,  today.minusDays(7),     sp.get("insumos")));
        map.put("Salsa huancaína (crema)",ing("Salsa huancaína (crema)",cat.get("Condimentos y Salsas"),"litros",   5,    1,  null,                   sp.get("insumos")));
        // ⚠ BAJO STOCK: mayonesa (0.3 de 1)
        map.put("Mayonesa",               ing("Mayonesa",               cat.get("Condimentos y Salsas"),"litros", 0.3,    1,  null,                   sp.get("insumos")));
        map.put("Kétchup",                ing("Kétchup",                cat.get("Condimentos y Salsas"),"litros",   4,    1,  null,                   sp.get("insumos")));
        map.put("Ají de pollería (crema)",ing("Ají de pollería (crema)",cat.get("Condimentos y Salsas"),"litros",   3,  0.5,  null,                   sp.get("insumos")));

        // ── Bebidas ────────────────────────────────────────────────────────
        map.put("Gaseosa 1.5L",           ing("Gaseosa 1.5L",           cat.get("Bebidas"),             "unidad",  48,   12,  null,                   sp.get("bebidas")));
        map.put("Gaseosa 500ml",          ing("Gaseosa 500ml",          cat.get("Bebidas"),             "unidad",  60,   12,  null,                   sp.get("bebidas")));
        map.put("Agua mineral 625ml",     ing("Agua mineral 625ml",     cat.get("Bebidas"),             "unidad",  48,   12,  null,                   sp.get("bebidas")));
        // ⚠ BAJO STOCK: chicha morada (0.5 de 2)
        map.put("Chicha morada 1L",       ing("Chicha morada 1L",       cat.get("Bebidas"),             "litros",  0.5,   2,  null,                   sp.get("bebidas")));

        // ── Descartables ───────────────────────────────────────────────────
        map.put("Bolsa de despacho",      ing("Bolsa de despacho",      cat.get("Descartables"),        "unidad", 200,   50,  null,                   sp.get("descartables")));
        map.put("Servilletas (paquete)",  ing("Servilletas (paquete)",  cat.get("Descartables"),        "unidad",  50,   10,  null,                   sp.get("descartables")));
        map.put("Bandeja de tecnopor",    ing("Bandeja de tecnopor",    cat.get("Descartables"),        "unidad", 100,   20,  null,                   sp.get("descartables")));

        // ── Combustibles ───────────────────────────────────────────────────
        // ⚠ BAJO STOCK: carbón vegetal (3 de 10)
        map.put("Carbón vegetal",         ing("Carbón vegetal",         cat.get("Combustibles"),        "kg",       3,   10,  null,                   sp.get("combustibles")));

        System.out.println("  [SEED] Ingredientes creados (incluye 5 bajo stock y 3 vencidos).");
        return map;
    }

    private ProductInventory ing(String name, CategoryInventory cat, String unit,
                                  double cantidad, double minimo, LocalDate expiry, Supplier supplier) {
        if (productInventoryRepository.existsByName(name)) {
            return productInventoryRepository.findAll().stream()
                    .filter(p -> p.getName().equals(name)).findFirst().orElseThrow();
        }
        ProductInventory p = new ProductInventory();
        p.setName(name);
        p.setCategoryInventory(cat);
        p.setUnitary(unit);
        p.setCantidad(BigDecimal.valueOf(cantidad));
        p.setStockMinimo(BigDecimal.valueOf(minimo));
        p.setFechaVencimiento(expiry);
        p.setSupplier(supplier);
        p.setStatus(true);
        return productInventoryRepository.save(p);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // CATEGORÍAS DE MENÚ
    // ══════════════════════════════════════════════════════════════════════════
    private Map<String, Category> seedMenuCategories() {
        if (categoryRepository.count() > 0) {
            Map<String, Category> existing = new HashMap<>();
            categoryRepository.findAll().forEach(c -> existing.put(c.getName(), c));
            return existing;
        }
        Map<String, Category> map = new HashMap<>();
        map.put("Pollos a la Brasa",  menuCat("Pollos a la Brasa",  "Pollos enteros y en porciones"));
        map.put("Combos",             menuCat("Combos",             "Combos especiales para grupos y familias"));
        map.put("Acompañamientos",    menuCat("Acompañamientos",    "Guarniciones y extras para tu pedido"));
        map.put("Bebidas",            menuCat("Bebidas",            "Gaseosas, aguas y bebidas naturales"));
        map.put("Extras y Salsas",    menuCat("Extras y Salsas",    "Salsas, aderezos y complementos"));
        System.out.println("  [SEED] Categorías de menú creadas.");
        return map;
    }

    private Category menuCat(String name, String desc) {
        Category c = new Category();
        c.setName(name); c.setDescription(desc); c.setStatus(true);
        return categoryRepository.save(c);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // PRODUCTOS DEL MENÚ
    // ══════════════════════════════════════════════════════════════════════════
    private Map<String, Product> seedMenuProducts(Map<String, Category> cats) {
        if (productRepository.count() > 0) {
            Map<String, Product> existing = new HashMap<>();
            productRepository.findAll().forEach(p -> existing.put(p.getName(), p));
            return existing;
        }
        Map<String, Product> map = new HashMap<>();
        Category pollos = cats.get("Pollos a la Brasa");
        Category combos = cats.get("Combos");
        Category acomps = cats.get("Acompañamientos");
        Category bebs   = cats.get("Bebidas");
        Category extras = cats.get("Extras y Salsas");

        map.put("Pollo Entero",          prod("Pollo Entero",          "Pollo a la brasa entero con papas y ensalada",          38.00, pollos));
        map.put("1/2 Pollo",             prod("1/2 Pollo",             "Media pollo a la brasa con papas y ensalada",           22.00, pollos));
        map.put("1/4 Pollo",             prod("1/4 Pollo",             "Cuarto de pollo a la brasa con papas y ensalada",       13.00, pollos));
        map.put("Pechuga a la Brasa",    prod("Pechuga a la Brasa",    "Pechuga entera a la brasa con papas",                   15.00, pollos));
        map.put("Pollo Personal",        prod("Pollo Personal",        "Porción personal de pollo con papas pequeñas",          11.00, pollos));
        map.put("Combo Familiar",        prod("Combo Familiar",        "1 pollo entero + 2 papas grandes + 4 gaseosas",        55.00, combos));
        map.put("Combo Pareja",          prod("Combo Pareja",          "1/2 pollo + 2 papas medianas + 2 gaseosas",            35.00, combos));
        map.put("Combo Personal",        prod("Combo Personal",        "1/4 pollo + papas + gaseosa",                          18.00, combos));
        map.put("Combo Ejecutivo",       prod("Combo Ejecutivo",       "1/4 pollo + arroz + ensalada + agua mineral",          16.00, combos));
        map.put("Mega Combo",            prod("Mega Combo",            "2 pollos enteros + 4 papas grandes + 8 gaseosas",      98.00, combos));
        map.put("Papas Fritas Chicas",   prod("Papas Fritas Chicas",   "Porción chica de papas fritas crujientes",              5.00, acomps));
        map.put("Papas Fritas Grandes",  prod("Papas Fritas Grandes",  "Porción grande de papas fritas crujientes",             8.00, acomps));
        map.put("Ensalada Fresca",       prod("Ensalada Fresca",       "Ensalada de lechuga, tomate y cebolla",                 4.00, acomps));
        map.put("Yuca Frita",            prod("Yuca Frita",            "Porción de yuca frita dorada",                         5.00, acomps));
        map.put("Camote Frito",          prod("Camote Frito",          "Porción de camote frito dulce",                        5.00, acomps));
        map.put("Coca-Cola 500ml",       prod("Coca-Cola 500ml",       "Gaseosa Coca-Cola botella personal",                   4.00, bebs));
        map.put("Inca Kola 500ml",       prod("Inca Kola 500ml",       "Gaseosa Inca Kola botella personal",                   4.00, bebs));
        map.put("Sprite 500ml",          prod("Sprite 500ml",          "Gaseosa Sprite botella personal",                      4.00, bebs));
        map.put("Agua Mineral 625ml",    prod("Agua Mineral 625ml",    "Agua mineral sin gas",                                 2.50, bebs));
        map.put("Chicha Morada 1L",      prod("Chicha Morada 1L",      "Chicha morada natural preparada en casa",              6.00, bebs));
        map.put("Crema de Ají",          prod("Crema de Ají",          "Salsa de ají especial de la casa",                     1.50, extras));
        map.put("Mayonesa Extra",        prod("Mayonesa Extra",        "Porción adicional de mayonesa",                        1.00, extras));
        map.put("Salsa Huancaína",       prod("Salsa Huancaína",       "Crema huancaína casera",                               2.00, extras));
        map.put("Anticuchos (3 piezas)", prod("Anticuchos (3 piezas)", "Anticuchos de corazón al carbón con papa",            10.00, extras));
        map.put("Pan de Mesa",           prod("Pan de Mesa",           "Pan francés calientito",                               0.50, extras));

        System.out.println("  [SEED] Productos del menú creados.");
        return map;
    }

    private Product prod(String name, String desc, double price, Category cat) {
        Product p = new Product();
        p.setName(name); p.setDescription(desc);
        p.setPrice(BigDecimal.valueOf(price));
        p.setCategory(cat); p.setStatus(true);
        return productRepository.save(p);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // RECETAS
    // ══════════════════════════════════════════════════════════════════════════
    private void seedRecipes(Map<String, Product> p, Map<String, ProductInventory> i) {
        if (recipeItemRepository.count() > 0) return;

        // Atajos
        ProductInventory polloCrudo   = i.get("Pollo entero (crudo)");
        ProductInventory polloTrozado = i.get("Pollo trozado (crudo)");
        ProductInventory condimento   = i.get("Condimento para pollo");
        ProductInventory ajo          = i.get("Ajo molido");
        ProductInventory sal          = i.get("Sal");
        ProductInventory carbon       = i.get("Carbón vegetal");
        ProductInventory papa         = i.get("Papa amarilla");
        ProductInventory papaBlanca   = i.get("Papa blanca");
        ProductInventory aceite       = i.get("Aceite vegetal");
        ProductInventory lechuga      = i.get("Lechuga");
        ProductInventory tomate       = i.get("Tomate");
        ProductInventory cebolla      = i.get("Cebolla roja");
        ProductInventory limon        = i.get("Limón");
        ProductInventory yuca         = i.get("Yuca");
        ProductInventory camote       = i.get("Camote");
        ProductInventory corazon      = i.get("Corazón de res");
        ProductInventory gaseosa15    = i.get("Gaseosa 1.5L");
        ProductInventory gaseosa05    = i.get("Gaseosa 500ml");
        ProductInventory agua         = i.get("Agua mineral 625ml");
        ProductInventory chicha       = i.get("Chicha morada 1L");
        ProductInventory salHuanc     = i.get("Salsa huancaína (crema)");
        ProductInventory mayo         = i.get("Mayonesa");
        ProductInventory ajiCrema     = i.get("Ají de pollería (crema)");

        // ── Pollos a la Brasa ─────────────────────────────────────────────
        recipe(p.get("Pollo Entero"),
                ri(polloCrudo,  1.50), ri(condimento, 0.050), ri(ajo,  0.020), ri(sal, 0.010), ri(carbon, 0.300));

        recipe(p.get("1/2 Pollo"),
                ri(polloCrudo,  0.80), ri(condimento, 0.025), ri(ajo,  0.010), ri(sal, 0.005), ri(carbon, 0.150));

        recipe(p.get("1/4 Pollo"),
                ri(polloCrudo,  0.40), ri(condimento, 0.015), ri(ajo,  0.005), ri(sal, 0.003), ri(carbon, 0.080));

        recipe(p.get("Pechuga a la Brasa"),
                ri(polloTrozado, 0.50), ri(condimento, 0.020), ri(sal, 0.005), ri(carbon, 0.100));

        recipe(p.get("Pollo Personal"),
                ri(polloCrudo,  0.35), ri(condimento, 0.015), ri(sal, 0.003), ri(carbon, 0.070));

        // ── Combos ────────────────────────────────────────────────────────
        recipe(p.get("Combo Familiar"),
                ri(polloCrudo,  1.50), ri(papa, 0.800), ri(gaseosa15, 4.0),
                ri(condimento,  0.050), ri(sal, 0.010), ri(carbon, 0.300));

        recipe(p.get("Combo Pareja"),
                ri(polloCrudo,  0.80), ri(papa, 0.400), ri(gaseosa05, 2.0),
                ri(condimento, 0.025), ri(sal, 0.005), ri(carbon, 0.150));

        recipe(p.get("Combo Personal"),
                ri(polloCrudo,  0.40), ri(papa, 0.300), ri(gaseosa05, 1.0),
                ri(condimento, 0.015), ri(sal, 0.003), ri(carbon, 0.080));

        recipe(p.get("Combo Ejecutivo"),
                ri(polloCrudo,  0.40), ri(papaBlanca, 0.300), ri(agua, 1.0),
                ri(lechuga, 0.04), ri(tomate, 0.03), ri(condimento, 0.015),
                ri(sal, 0.003), ri(carbon, 0.080));

        recipe(p.get("Mega Combo"),
                ri(polloCrudo,  3.00), ri(papa, 1.600), ri(gaseosa15, 8.0),
                ri(condimento, 0.100), ri(sal, 0.020), ri(carbon, 0.600));

        // ── Acompañamientos ───────────────────────────────────────────────
        recipe(p.get("Papas Fritas Chicas"),
                ri(papa, 0.300), ri(aceite, 0.050), ri(sal, 0.005));

        recipe(p.get("Papas Fritas Grandes"),
                ri(papa, 0.500), ri(aceite, 0.080), ri(sal, 0.008));

        recipe(p.get("Ensalada Fresca"),
                ri(lechuga, 0.080), ri(tomate, 0.060), ri(cebolla, 0.030),
                ri(sal, 0.003), ri(limon, 1.0));

        recipe(p.get("Yuca Frita"),
                ri(yuca, 0.350), ri(aceite, 0.040), ri(sal, 0.005));

        recipe(p.get("Camote Frito"),
                ri(camote, 0.300), ri(aceite, 0.035), ri(sal, 0.003));

        // ── Bebidas ───────────────────────────────────────────────────────
        recipe(p.get("Coca-Cola 500ml"),  ri(gaseosa05, 1.0));
        recipe(p.get("Inca Kola 500ml"),  ri(gaseosa05, 1.0));
        recipe(p.get("Sprite 500ml"),     ri(gaseosa05, 1.0));
        recipe(p.get("Agua Mineral 625ml"), ri(agua, 1.0));
        recipe(p.get("Chicha Morada 1L"), ri(chicha, 1.0));

        // ── Extras y Salsas ───────────────────────────────────────────────
        recipe(p.get("Crema de Ají"),     ri(ajiCrema, 0.050));
        recipe(p.get("Mayonesa Extra"),   ri(mayo, 0.050));
        recipe(p.get("Salsa Huancaína"),  ri(salHuanc, 0.100));

        recipe(p.get("Anticuchos (3 piezas)"),
                ri(corazon, 0.150), ri(sal, 0.003), ri(condimento, 0.010), ri(carbon, 0.050));

        // Pan de Mesa no tiene ingredientes de inventario

        System.out.println("  [SEED] Recetas creadas para todos los productos.");
    }

    private void recipe(Product product, RecipeItem... items) {
        if (product == null) return;
        for (RecipeItem item : items) {
            if (item == null || item.getIngredient() == null) continue;
            item.setProduct(product);
            recipeItemRepository.save(item);
        }
    }

    private RecipeItem ri(ProductInventory ingredient, double quantity) {
        if (ingredient == null) return null;
        RecipeItem item = new RecipeItem();
        item.setIngredient(ingredient);
        item.setQuantity(BigDecimal.valueOf(quantity));
        return item;
    }
}
