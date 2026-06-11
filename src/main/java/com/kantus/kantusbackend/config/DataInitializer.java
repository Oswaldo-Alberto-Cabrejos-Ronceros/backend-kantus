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
        map.put("carnes",       supplier("Carnes y Cortes El Rancho", "20556677889", "Pedro Ramírez",   "ventas@elrancho.com.pe",     "994-220-118"));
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
        map.put("Carnes y Aves",       invCat("Carnes y Aves",       "Pollo, cerdo, res, chorizo y vísceras"));
        map.put("Tubérculos",           invCat("Tubérculos",           "Papas, camote y yuca"));
        map.put("Aceites y Grasas",     invCat("Aceites y Grasas",    "Aceites vegetales y manteca"));
        map.put("Verduras y Ensaladas", invCat("Verduras y Ensaladas","Lechuga, tomate, cebolla, choclo, etc."));
        map.put("Condimentos y Salsas", invCat("Condimentos y Salsas","Sal, especias, aderezos y cremas"));
        map.put("Abarrotes",            invCat("Abarrotes",            "Arroz, huevo, harina, sillao, azúcar"));
        map.put("Congelados",           invCat("Congelados",           "Tequeños, embutidos y quesos"));
        map.put("Bebidas",              invCat("Bebidas",              "Gaseosas, agua, jugos y cervezas"));
        map.put("Postres",              invCat("Postres",              "Postres y helados listos para servir"));
        map.put("Descartables",         invCat("Descartables",         "Envases, bolsas y servilletas"));
        map.put("Combustibles",         invCat("Combustibles",         "Carbón, leña y gas"));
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
        map.put("Alitas de pollo (crudo)",ing("Alitas de pollo (crudo)",cat.get("Carnes y Aves"),       "kg",      15,    4,  null,                   sp.get("avicola")));
        map.put("Mollejas de pollo",      ing("Mollejas de pollo",      cat.get("Carnes y Aves"),       "kg",       6,    2,  null,                   sp.get("avicola")));
        map.put("Corazón de res",         ing("Corazón de res",         cat.get("Carnes y Aves"),       "kg",       8,    2,  null,                   sp.get("carnes")));
        map.put("Churrasco de res (crudo)",ing("Churrasco de res (crudo)",cat.get("Carnes y Aves"),     "kg",      12,    3,  null,                   sp.get("carnes")));
        map.put("Chuleta de cerdo (cruda)",ing("Chuleta de cerdo (cruda)",cat.get("Carnes y Aves"),     "kg",      12,    3,  null,                   sp.get("carnes")));
        map.put("Chorizo parrillero",     ing("Chorizo parrillero",     cat.get("Carnes y Aves"),       "kg",      10,    2,  null,                   sp.get("carnes")));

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
        map.put("Cebolla china",          ing("Cebolla china",          cat.get("Verduras y Ensaladas"),"kg",       3,    1,  null,                   sp.get("distribuidora")));
        map.put("Choclo",                 ing("Choclo",                 cat.get("Verduras y Ensaladas"),"unidad",  40,   10,  null,                   sp.get("distribuidora")));
        // ⚠ VENCIDO: limón
        map.put("Limón",                  ing("Limón",                  cat.get("Verduras y Ensaladas"),"unidad", 100,   20,  today.minusDays(3),     sp.get("distribuidora")));
        // ⚠ BAJO STOCK: ají amarillo (1 de 5)
        map.put("Ají amarillo",           ing("Ají amarillo",           cat.get("Verduras y Ensaladas"),"unidad",   1,    5,  null,                   sp.get("distribuidora")));

        // ── Condimentos y Salsas ───────────────────────────────────────────
        map.put("Sal",                    ing("Sal",                    cat.get("Condimentos y Salsas"),"kg",      10,    2,  null,                   sp.get("insumos")));
        map.put("Condimento para pollo",  ing("Condimento para pollo",  cat.get("Condimentos y Salsas"),"kg",       5,    1,  null,                   sp.get("insumos")));
        map.put("Ají panca (pasta)",      ing("Ají panca (pasta)",      cat.get("Condimentos y Salsas"),"kg",       3,    1,  null,                   sp.get("insumos")));
        map.put("Salsa BBQ",              ing("Salsa BBQ",              cat.get("Condimentos y Salsas"),"litros",   4,    1,  null,                   sp.get("insumos")));
        // ⚠ VENCIDO: ajo molido
        map.put("Ajo molido",             ing("Ajo molido",             cat.get("Condimentos y Salsas"),"kg",       2,  0.5,  today.minusDays(5),     sp.get("insumos")));
        // ⚠ BAJO STOCK: orégano (0.05 de 0.2)
        map.put("Orégano",                ing("Orégano",                cat.get("Condimentos y Salsas"),"kg",    0.05,  0.2,  null,                   sp.get("insumos")));
        // ⚠ VENCIDO: comino
        map.put("Comino",                 ing("Comino",                 cat.get("Condimentos y Salsas"),"kg",    0.05,  0.2,  today.minusDays(7),     sp.get("insumos")));
        // Cremas de cortesía (se sirven gratis en mesa) — se controlan por inventario, no se venden
        map.put("Salsa huancaína (crema)",ing("Salsa huancaína (crema)",cat.get("Condimentos y Salsas"),"litros",   5,    1,  null,                   sp.get("insumos")));
        // ⚠ BAJO STOCK: mayonesa (0.3 de 1)
        map.put("Mayonesa",               ing("Mayonesa",               cat.get("Condimentos y Salsas"),"litros", 0.3,    1,  null,                   sp.get("insumos")));
        map.put("Kétchup",                ing("Kétchup",                cat.get("Condimentos y Salsas"),"litros",   4,    1,  null,                   sp.get("insumos")));
        map.put("Mostaza",                ing("Mostaza",                cat.get("Condimentos y Salsas"),"litros",   3,    1,  null,                   sp.get("insumos")));
        map.put("Ají de pollería (crema)",ing("Ají de pollería (crema)",cat.get("Condimentos y Salsas"),"litros",   3,  0.5,  null,                   sp.get("insumos")));

        // ── Abarrotes ──────────────────────────────────────────────────────
        map.put("Arroz",                  ing("Arroz",                  cat.get("Abarrotes"),           "kg",      50,   10,  null,                   sp.get("insumos")));
        map.put("Huevo",                  ing("Huevo",                  cat.get("Abarrotes"),           "unidad", 120,   24,  null,                   sp.get("distribuidora")));
        map.put("Harina para apanar",     ing("Harina para apanar",     cat.get("Abarrotes"),           "kg",       8,    2,  null,                   sp.get("insumos")));
        map.put("Sillao (salsa de soya)", ing("Sillao (salsa de soya)", cat.get("Abarrotes"),           "litros",   4,    1,  null,                   sp.get("insumos")));
        map.put("Azúcar",                 ing("Azúcar",                 cat.get("Abarrotes"),           "kg",      10,    2,  null,                   sp.get("insumos")));

        // ── Congelados ─────────────────────────────────────────────────────
        map.put("Tequeños (congelados)",  ing("Tequeños (congelados)",  cat.get("Congelados"),          "unidad", 120,   24,  null,                   sp.get("insumos")));
        map.put("Hot dog",                ing("Hot dog",                cat.get("Congelados"),          "unidad",  60,   12,  null,                   sp.get("insumos")));
        map.put("Queso fresco",           ing("Queso fresco",           cat.get("Congelados"),          "kg",       4,    1,  null,                   sp.get("distribuidora")));

        // ── Bebidas ────────────────────────────────────────────────────────
        map.put("Gaseosa 1.5L",           ing("Gaseosa 1.5L",           cat.get("Bebidas"),             "unidad",  48,   12,  null,                   sp.get("bebidas")));
        map.put("Gaseosa 1L",             ing("Gaseosa 1L",             cat.get("Bebidas"),             "unidad",  48,   12,  null,                   sp.get("bebidas")));
        map.put("Gaseosa 500ml",          ing("Gaseosa 500ml",          cat.get("Bebidas"),             "unidad",  60,   12,  null,                   sp.get("bebidas")));
        map.put("Agua mineral 625ml",     ing("Agua mineral 625ml",     cat.get("Bebidas"),             "unidad",  48,   12,  null,                   sp.get("bebidas")));
        map.put("Cerveza 305ml",          ing("Cerveza 305ml",          cat.get("Bebidas"),             "unidad",  72,   24,  null,                   sp.get("bebidas")));
        map.put("Pulpa de maracuyá",      ing("Pulpa de maracuyá",      cat.get("Bebidas"),             "litros",   4,    1,  null,                   sp.get("bebidas")));
        // ⚠ BAJO STOCK: chicha morada (0.5 de 2)
        map.put("Chicha morada 1L",       ing("Chicha morada 1L",       cat.get("Bebidas"),             "litros",  0.5,   2,  null,                   sp.get("bebidas")));

        // ── Postres ────────────────────────────────────────────────────────
        map.put("Torta de chocolate (porción)", ing("Torta de chocolate (porción)", cat.get("Postres"), "unidad", 20, 5,  null,                   sp.get("distribuidora")));
        map.put("Mazamorra morada",       ing("Mazamorra morada",       cat.get("Postres"),             "litros",   6,    2,  null,                   sp.get("distribuidora")));
        map.put("Crema volteada (porción)",ing("Crema volteada (porción)",cat.get("Postres"),           "unidad",  18,    5,  null,                   sp.get("distribuidora")));
        map.put("Helado",                 ing("Helado",                 cat.get("Postres"),             "litros",   8,    2,  null,                   sp.get("bebidas")));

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
        map.put("Entradas",            menuCat("Entradas",            "Piqueos y entradas para compartir"));
        map.put("Pollos a la Brasa",   menuCat("Pollos a la Brasa",   "Nuestra especialidad, macerada 24 h y cocida al carbón"));
        map.put("Parrillas",           menuCat("Parrillas",           "Cortes y brochetas a la parrilla al carbón"));
        map.put("Broaster y Mostritos",menuCat("Broaster y Mostritos","Pollo broaster crocante, mostritos y chaufa"));
        map.put("Guarniciones",        menuCat("Guarniciones",        "Acompañamientos para complementar tu plato"));
        map.put("Bebidas",             menuCat("Bebidas",             "Gaseosas, refrescos naturales y cervezas"));
        map.put("Postres",             menuCat("Postres",             "Postres caseros para cerrar con dulce"));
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
    //   Nota: en una pollería real las cremas (ají, mayonesa, mostaza, kétchup)
    //   se sirven GRATIS y a discreción. Por eso no existen como productos
    //   cobrables; se controlan por inventario y se mencionan en las descripciones.
    // ══════════════════════════════════════════════════════════════════════════
    private Map<String, Product> seedMenuProducts(Map<String, Category> cats) {
        if (productRepository.count() > 0) {
            Map<String, Product> existing = new HashMap<>();
            productRepository.findAll().forEach(p -> existing.put(p.getName(), p));
            return existing;
        }
        Map<String, Product> map = new HashMap<>();
        Category entradas = cats.get("Entradas");
        Category pollos   = cats.get("Pollos a la Brasa");
        Category parril   = cats.get("Parrillas");
        Category broaster = cats.get("Broaster y Mostritos");
        Category guarn    = cats.get("Guarniciones");
        Category bebs     = cats.get("Bebidas");
        Category postres  = cats.get("Postres");

        // ── Entradas ───────────────────────────────────────────────────────
        map.put("Tequeños de Queso (8 u.)", prod("Tequeños de Queso (8 u.)",
                "Crujientes rollitos de masa wantán rellenos de queso fresco fundido, acompañados de salsa de guacamole de la casa.", 16.00, entradas));
        map.put("Salchipapa Clásica", prod("Salchipapa Clásica",
                "Generosa porción de papas fritas doradas con hot dog en rodajas, coronada con nuestras cremas de la casa.", 13.00, entradas));
        map.put("Anticuchos de Corazón (3 palitos)", prod("Anticuchos de Corazón (3 palitos)",
                "Tradicionales anticuchos de corazón de res macerados en ají panca y comino, asados al carbón, con papa dorada y choclo.", 18.00, entradas));
        map.put("Mollejitas a la Parrilla", prod("Mollejitas a la Parrilla",
                "Mollejas de pollo doraditas al carbón, sazonadas al estilo criollo y servidas bien crocantes.", 15.00, entradas));
        map.put("Choclo con Queso", prod("Choclo con Queso",
                "Choclo serrano tierno y caliente acompañado de una buena tajada de queso fresco.", 8.00, entradas));

        // ── Pollos a la Brasa (incluyen papas, ensalada y cremas a discreción) ──
        map.put("Pollo a la Brasa Entero", prod("Pollo a la Brasa Entero",
                "Pollo entero macerado 24 horas en nuestra receta secreta y cocido al carbón. Incluye papas fritas, ensalada fresca y cremas de la casa a discreción.", 62.00, pollos));
        map.put("1/2 Pollo a la Brasa", prod("1/2 Pollo a la Brasa",
                "Medio pollo a la brasa jugoso y dorado. Incluye papas fritas, ensalada fresca y cremas de la casa a discreción.", 36.00, pollos));
        map.put("1/4 Pollo a la Brasa", prod("1/4 Pollo a la Brasa",
                "Un cuarto de pollo a la brasa (pecho o pierna a elección). Incluye papas fritas, ensalada fresca y cremas de la casa a discreción.", 21.00, pollos));
        map.put("1/8 Pollo a la Brasa", prod("1/8 Pollo a la Brasa",
                "Presa personal de pollo a la brasa. Incluye papas fritas, ensalada y cremas de la casa a discreción.", 14.00, pollos));

        // ── Parrillas ──────────────────────────────────────────────────────
        map.put("Parrilla Personal", prod("Parrilla Personal",
                "Brocheta de pollo, chorizo parrillero y chuleta de cerdo asados al carbón, sobre cama de papas doradas, con choclo y ensalada criolla.", 33.00, parril));
        map.put("Parrilla Mixta (2 personas)", prod("Parrilla Mixta (2 personas)",
                "Selección de cortes a la parrilla: churrasco de res, chuleta de cerdo, chorizo y brocheta de pollo, con papas, choclo y ensalada criolla.", 58.00, parril));
        map.put("Parrilla Familiar (4 personas)", prod("Parrilla Familiar (4 personas)",
                "Abundante tabla al carbón: churrasco, chuleta, chorizo, anticuchos y brochetas de pollo, acompañada de papas, choclo, yuca frita y ensalada.", 110.00, parril));
        map.put("Churrasco a la Parrilla", prod("Churrasco a la Parrilla",
                "Jugoso bife de res a la parrilla en su punto, con papas doradas y ensalada fresca.", 29.00, parril));
        map.put("Chuleta de Cerdo a la Parrilla", prod("Chuleta de Cerdo a la Parrilla",
                "Chuleta de cerdo marinada en hierbas y ajo, asada al carbón, con papas doradas y ensalada.", 25.00, parril));
        map.put("Alitas BBQ (8 u.)", prod("Alitas BBQ (8 u.)",
                "Crocantes alitas de pollo bañadas en nuestra salsa BBQ ahumada de la casa, acompañadas de papas fritas.", 23.00, parril));
        map.put("Brochetas de Pollo (2 u.)", prod("Brochetas de Pollo (2 u.)",
                "Brochetas de pollo macerado y verduras asadas al carbón, con papas doradas.", 18.00, parril));

        // ── Broaster y Mostritos ───────────────────────────────────────────
        map.put("Pollo Broaster 1/4", prod("Pollo Broaster 1/4",
                "Cuarto de pollo apanado y frito al estilo broaster, súper crocante por fuera y jugoso por dentro. Incluye papas fritas y cremas a discreción.", 19.00, broaster));
        map.put("Mostrito", prod("Mostrito",
                "La combinación favorita: 1/4 de pollo broaster + arroz chaufa de pollo + papas fritas. Para los que quieren de todo.", 25.00, broaster));
        map.put("Chaufa de Pollo", prod("Chaufa de Pollo",
                "Arroz chaufa salteado al wok con trozos de pollo, huevo, cebolla china y sillao, al estilo chifa peruano.", 16.00, broaster));

        // ── Guarniciones ───────────────────────────────────────────────────
        map.put("Papas Fritas", prod("Papas Fritas",
                "Porción de papas fritas crocantes y doraditas.", 8.00, guarn));
        map.put("Papas Fritas Familiar", prod("Papas Fritas Familiar",
                "Porción familiar de papas fritas para compartir.", 14.00, guarn));
        map.put("Ensalada Fresca", prod("Ensalada Fresca",
                "Lechuga, tomate y cebolla frescos aderezados con limón.", 7.00, guarn));
        map.put("Ensalada Criolla", prod("Ensalada Criolla",
                "Cebolla en pluma, tomate, ají y culantro al toque de limón.", 6.00, guarn));
        map.put("Arroz Chaufa", prod("Arroz Chaufa",
                "Porción de arroz chaufa salteado al wok con huevo, cebolla china y sillao.", 12.00, guarn));
        map.put("Yuca Frita", prod("Yuca Frita",
                "Yuca sancochada y frita, dorada por fuera y suave por dentro.", 8.00, guarn));
        map.put("Camote Frito", prod("Camote Frito",
                "Bastones de camote frito de sabor dulce y crocante.", 8.00, guarn));
        map.put("Porción de Arroz", prod("Porción de Arroz",
                "Porción de arroz blanco graneado.", 4.00, guarn));
        map.put("Choclo", prod("Choclo",
                "Choclo serrano tierno y caliente.", 5.00, guarn));

        // ── Bebidas ────────────────────────────────────────────────────────
        map.put("Gaseosa Personal 500ml", prod("Gaseosa Personal 500ml",
                "Gaseosa personal bien helada (Inca Kola, Coca-Cola o Sprite).", 5.00, bebs));
        map.put("Gaseosa 1L", prod("Gaseosa 1L",
                "Gaseosa de un litro para compartir.", 8.00, bebs));
        map.put("Gaseosa 1.5L", prod("Gaseosa 1.5L",
                "Gaseosa de litro y medio, ideal para la familia.", 10.00, bebs));
        map.put("Chicha Morada (vaso)", prod("Chicha Morada (vaso)",
                "Vaso de chicha morada natural preparada en casa.", 5.00, bebs));
        map.put("Chicha Morada (jarra 1L)", prod("Chicha Morada (jarra 1L)",
                "Jarra de chicha morada natural preparada en casa.", 12.00, bebs));
        map.put("Limonada Frozen (jarra)", prod("Limonada Frozen (jarra)",
                "Refrescante jarra de limonada frozen recién hecha.", 13.00, bebs));
        map.put("Maracuyá (jarra)", prod("Maracuyá (jarra)",
                "Jarra de refresco natural de maracuyá, dulce y ácido en su punto.", 14.00, bebs));
        map.put("Agua Mineral 625ml", prod("Agua Mineral 625ml",
                "Agua mineral sin gas.", 3.50, bebs));
        map.put("Cerveza 305ml", prod("Cerveza 305ml",
                "Cerveza nacional bien helada (Pilsen, Cusqueña o Cristal).", 9.00, bebs));

        // ── Postres ────────────────────────────────────────────────────────
        map.put("Torta de Chocolate", prod("Torta de Chocolate",
                "Porción de húmeda torta de chocolate de tres capas.", 11.00, postres));
        map.put("Mazamorra Morada", prod("Mazamorra Morada",
                "Tradicional mazamorra morada espesa con frutas.", 8.00, postres));
        map.put("Crema Volteada", prod("Crema Volteada",
                "Suave flan casero con caramelo natural.", 8.00, postres));
        map.put("Helado (2 bochas)", prod("Helado (2 bochas)",
                "Dos bochas de helado a elección (vainilla, chocolate o fresa).", 8.00, postres));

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

        // Atajos a ingredientes
        ProductInventory polloEntero  = i.get("Pollo entero (crudo)");
        ProductInventory polloTrozado = i.get("Pollo trozado (crudo)");
        ProductInventory alitas       = i.get("Alitas de pollo (crudo)");
        ProductInventory mollejas     = i.get("Mollejas de pollo");
        ProductInventory corazon      = i.get("Corazón de res");
        ProductInventory churrasco    = i.get("Churrasco de res (crudo)");
        ProductInventory chuleta      = i.get("Chuleta de cerdo (cruda)");
        ProductInventory chorizo      = i.get("Chorizo parrillero");
        ProductInventory condimento   = i.get("Condimento para pollo");
        ProductInventory ajo          = i.get("Ajo molido");
        ProductInventory ajiPanca     = i.get("Ají panca (pasta)");
        ProductInventory salsaBBQ     = i.get("Salsa BBQ");
        ProductInventory sal          = i.get("Sal");
        ProductInventory carbon       = i.get("Carbón vegetal");
        ProductInventory papa         = i.get("Papa amarilla");
        ProductInventory papaBlanca   = i.get("Papa blanca");
        ProductInventory aceite       = i.get("Aceite vegetal");
        ProductInventory lechuga      = i.get("Lechuga");
        ProductInventory tomate       = i.get("Tomate");
        ProductInventory cebolla      = i.get("Cebolla roja");
        ProductInventory cebollaChina = i.get("Cebolla china");
        ProductInventory choclo       = i.get("Choclo");
        ProductInventory limon        = i.get("Limón");
        ProductInventory yuca         = i.get("Yuca");
        ProductInventory camote       = i.get("Camote");
        ProductInventory arroz        = i.get("Arroz");
        ProductInventory huevo        = i.get("Huevo");
        ProductInventory harina       = i.get("Harina para apanar");
        ProductInventory sillao       = i.get("Sillao (salsa de soya)");
        ProductInventory azucar       = i.get("Azúcar");
        ProductInventory tequenos     = i.get("Tequeños (congelados)");
        ProductInventory hotdog       = i.get("Hot dog");
        ProductInventory queso        = i.get("Queso fresco");
        ProductInventory gaseosa15    = i.get("Gaseosa 1.5L");
        ProductInventory gaseosa1L    = i.get("Gaseosa 1L");
        ProductInventory gaseosa05    = i.get("Gaseosa 500ml");
        ProductInventory agua         = i.get("Agua mineral 625ml");
        ProductInventory cerveza      = i.get("Cerveza 305ml");
        ProductInventory maracuya     = i.get("Pulpa de maracuyá");
        ProductInventory chicha       = i.get("Chicha morada 1L");
        ProductInventory tortaChoc    = i.get("Torta de chocolate (porción)");
        ProductInventory mazamorra    = i.get("Mazamorra morada");
        ProductInventory cremaVolt    = i.get("Crema volteada (porción)");
        ProductInventory helado       = i.get("Helado");

        // ── Entradas ───────────────────────────────────────────────────────
        recipe(p.get("Tequeños de Queso (8 u.)"),
                ri(tequenos, 8.0), ri(queso, 0.060));

        recipe(p.get("Salchipapa Clásica"),
                ri(papa, 0.350), ri(hotdog, 2.0), ri(aceite, 0.050), ri(sal, 0.005));

        recipe(p.get("Anticuchos de Corazón (3 palitos)"),
                ri(corazon, 0.180), ri(ajiPanca, 0.015), ri(condimento, 0.010),
                ri(sal, 0.003), ri(carbon, 0.060), ri(papa, 0.100), ri(choclo, 1.0));

        recipe(p.get("Mollejitas a la Parrilla"),
                ri(mollejas, 0.200), ri(condimento, 0.010), ri(sal, 0.003), ri(carbon, 0.050));

        recipe(p.get("Choclo con Queso"),
                ri(choclo, 1.0), ri(queso, 0.080));

        // ── Pollos a la Brasa ─────────────────────────────────────────────
        recipe(p.get("Pollo a la Brasa Entero"),
                ri(polloEntero, 1.50), ri(condimento, 0.050), ri(ajo, 0.020), ri(sal, 0.010),
                ri(carbon, 0.300), ri(papa, 0.400), ri(lechuga, 0.050), ri(tomate, 0.040));

        recipe(p.get("1/2 Pollo a la Brasa"),
                ri(polloEntero, 0.80), ri(condimento, 0.025), ri(ajo, 0.010), ri(sal, 0.005),
                ri(carbon, 0.150), ri(papa, 0.250), ri(lechuga, 0.030), ri(tomate, 0.025));

        recipe(p.get("1/4 Pollo a la Brasa"),
                ri(polloEntero, 0.40), ri(condimento, 0.015), ri(ajo, 0.005), ri(sal, 0.003),
                ri(carbon, 0.080), ri(papa, 0.150), ri(lechuga, 0.020), ri(tomate, 0.015));

        recipe(p.get("1/8 Pollo a la Brasa"),
                ri(polloEntero, 0.20), ri(condimento, 0.008), ri(sal, 0.002),
                ri(carbon, 0.050), ri(papa, 0.100), ri(lechuga, 0.015));

        // ── Parrillas ──────────────────────────────────────────────────────
        recipe(p.get("Parrilla Personal"),
                ri(polloTrozado, 0.200), ri(chorizo, 0.100), ri(chuleta, 0.150),
                ri(papa, 0.200), ri(choclo, 1.0), ri(condimento, 0.010), ri(sal, 0.004), ri(carbon, 0.150));

        recipe(p.get("Parrilla Mixta (2 personas)"),
                ri(churrasco, 0.250), ri(chuleta, 0.200), ri(chorizo, 0.150), ri(polloTrozado, 0.200),
                ri(papa, 0.400), ri(choclo, 2.0), ri(condimento, 0.020), ri(sal, 0.008), ri(carbon, 0.300));

        recipe(p.get("Parrilla Familiar (4 personas)"),
                ri(churrasco, 0.500), ri(chuleta, 0.400), ri(chorizo, 0.300), ri(polloTrozado, 0.400),
                ri(corazon, 0.200), ri(papa, 0.800), ri(choclo, 4.0), ri(yuca, 0.300),
                ri(condimento, 0.040), ri(sal, 0.015), ri(carbon, 0.600));

        recipe(p.get("Churrasco a la Parrilla"),
                ri(churrasco, 0.300), ri(papa, 0.300), ri(lechuga, 0.040), ri(tomate, 0.030),
                ri(sal, 0.004), ri(carbon, 0.150));

        recipe(p.get("Chuleta de Cerdo a la Parrilla"),
                ri(chuleta, 0.300), ri(papa, 0.300), ri(ajo, 0.005), ri(condimento, 0.010),
                ri(sal, 0.004), ri(carbon, 0.150));

        recipe(p.get("Alitas BBQ (8 u.)"),
                ri(alitas, 0.500), ri(salsaBBQ, 0.080), ri(papa, 0.200), ri(aceite, 0.050), ri(sal, 0.004));

        recipe(p.get("Brochetas de Pollo (2 u.)"),
                ri(polloTrozado, 0.300), ri(ajiPanca, 0.010), ri(condimento, 0.010),
                ri(papa, 0.150), ri(sal, 0.004), ri(carbon, 0.100));

        // ── Broaster y Mostritos ───────────────────────────────────────────
        recipe(p.get("Pollo Broaster 1/4"),
                ri(polloTrozado, 0.400), ri(harina, 0.050), ri(aceite, 0.150),
                ri(sal, 0.004), ri(papa, 0.200));

        recipe(p.get("Mostrito"),
                ri(polloTrozado, 0.300), ri(harina, 0.040), ri(aceite, 0.130), ri(papa, 0.150),
                ri(arroz, 0.150), ri(huevo, 1.0), ri(sillao, 0.010), ri(cebollaChina, 0.020));

        recipe(p.get("Chaufa de Pollo"),
                ri(arroz, 0.200), ri(polloTrozado, 0.120), ri(huevo, 1.0),
                ri(sillao, 0.015), ri(cebollaChina, 0.030), ri(aceite, 0.030));

        // ── Guarniciones ───────────────────────────────────────────────────
        recipe(p.get("Papas Fritas"),
                ri(papa, 0.400), ri(aceite, 0.060), ri(sal, 0.006));

        recipe(p.get("Papas Fritas Familiar"),
                ri(papa, 0.700), ri(aceite, 0.100), ri(sal, 0.010));

        recipe(p.get("Ensalada Fresca"),
                ri(lechuga, 0.080), ri(tomate, 0.060), ri(cebolla, 0.030), ri(limon, 1.0), ri(sal, 0.003));

        recipe(p.get("Ensalada Criolla"),
                ri(cebolla, 0.100), ri(tomate, 0.040), ri(limon, 1.0), ri(sal, 0.002));

        recipe(p.get("Arroz Chaufa"),
                ri(arroz, 0.200), ri(huevo, 1.0), ri(sillao, 0.015),
                ri(cebollaChina, 0.030), ri(aceite, 0.030));

        recipe(p.get("Yuca Frita"),
                ri(yuca, 0.350), ri(aceite, 0.040), ri(sal, 0.005));

        recipe(p.get("Camote Frito"),
                ri(camote, 0.300), ri(aceite, 0.035), ri(sal, 0.003));

        recipe(p.get("Porción de Arroz"),
                ri(arroz, 0.150), ri(sal, 0.002));

        recipe(p.get("Choclo"),
                ri(choclo, 1.0));

        // ── Bebidas ────────────────────────────────────────────────────────
        recipe(p.get("Gaseosa Personal 500ml"), ri(gaseosa05, 1.0));
        recipe(p.get("Gaseosa 1L"),             ri(gaseosa1L, 1.0));
        recipe(p.get("Gaseosa 1.5L"),           ri(gaseosa15, 1.0));
        recipe(p.get("Chicha Morada (vaso)"),   ri(chicha, 0.300));
        recipe(p.get("Chicha Morada (jarra 1L)"), ri(chicha, 1.0));
        recipe(p.get("Limonada Frozen (jarra)"), ri(limon, 8.0), ri(azucar, 0.100));
        recipe(p.get("Maracuyá (jarra)"),       ri(maracuya, 0.300), ri(azucar, 0.100));
        recipe(p.get("Agua Mineral 625ml"),     ri(agua, 1.0));
        recipe(p.get("Cerveza 305ml"),          ri(cerveza, 1.0));

        // ── Postres ────────────────────────────────────────────────────────
        recipe(p.get("Torta de Chocolate"),  ri(tortaChoc, 1.0));
        recipe(p.get("Mazamorra Morada"),    ri(mazamorra, 0.250));
        recipe(p.get("Crema Volteada"),      ri(cremaVolt, 1.0));
        recipe(p.get("Helado (2 bochas)"),   ri(helado, 0.150));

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
