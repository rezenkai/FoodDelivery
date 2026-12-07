# FoodDelivery — Java Swing Management System

## 1. Описание проекта

**FoodDelivery** — настольное Java-приложение для управления доставками еды, подключённое к базе данных PostgreSQL.

Программа позволяет добавлять, просматривать, редактировать и удалять доставки, искать записи, сортировать их и анализировать статистику.

Проект разработан с использованием принципов ООП, SOLID, паттерна Strategy, коллекций Java и многопоточности.

**Используемые технологии:**

- Java 21
- Java Swing и AWT
- PostgreSQL
- JDBC
- Maven
- Git и GitHub

## 2. Возможности приложения

1. Просмотр доставок в таблице `JTable`.
2. Добавление новой доставки — `Add`.
3. Редактирование выбранной доставки — `Edit`.
4. Удаление доставки — `Delete`.
5. Обновление таблицы — `Refresh`.
6. Поиск по ID, блюду, клиенту, ресторану и статусу.
7. Сортировка по ID или приоритету доставки.
8. Подсчёт общего количества доставок, доставленных заказов и уникальных ресторанов.
9. Фоновое выполнение запросов PostgreSQL.
10. Дополнительная страница с компонентами Java Swing.

## 3. Структура проекта

```text
FoodDelivery/
├── sql/
│   └── schema.sql
├── src/main/java/com/fooddelivery/
│   ├── application/
│   │   ├── DeliveryService.java
│   │   ├── DeliverySummary.java
│   │   └── LoadDeliveriesTask.java
│   ├── domain/
│   │   ├── Delivery.java
│   │   ├── DeliveryRepository.java
│   │   ├── SortStrategy.java
│   │   ├── ByIdStrategy.java
│   │   └── AttentionStrategy.java
│   ├── infrastructure/
│   │   ├── DBConnection.java
│   │   └── JdbcDeliveryRepository.java
│   └── presentation/
│       ├── Main.java
│       ├── Dashboard.java
│       ├── DeliveryController.java
│       ├── ComponentsPanel.java
│       └── AppStyle.java
├── pom.xml
└── .gitignore
```

Проект разделён на четыре слоя:

| Слой | Назначение |
|---|---|
| `domain` | Модели, интерфейсы и правила предметной области |
| `application` | Бизнес-логика, обработка коллекций и задачи |
| `infrastructure` | JDBC и подключение к PostgreSQL |
| `presentation` | Графический интерфейс и обработка действий пользователя |

Такое разделение уменьшает связанность компонентов и позволяет изменять реализацию базы данных или интерфейса независимо от основной логики.

---

# 4. Разбор Java-классов для защиты

## 4.1. Domain — предметная область

### Delivery.java

Представляет одну доставку и хранит её основные характеристики.

```java
public record Delivery(
    int id,
    int dishId,
    String dish,
    int customerId,
    String customer,
    String restaurant,
    int quantity,
    String status
)
```

**Разбор:**

- `record` — специальная конструкция Java для хранения набора данных.
- `int` — числовой тип.
- `String` — строковый тип.
- `id()` — автоматически созданный метод доступа.
- `status()` — возвращает статус доставки.
- `isDelivered()` — проверяет, равен ли статус значению `"Доставлен"`.
- `matches(String query)` — ищет текст запроса среди полей доставки.
- `toLowerCase(Locale.ROOT)` — приводит текст к нижнему регистру для поиска без учёта регистра.
- `contains()` — проверяет, содержится ли поисковая строка в тексте.
- `||` — логическое «ИЛИ»: достаточно одного совпадения.

**Для защиты:** Delivery — модель одной доставки. Она объединяет данные записи и простые операции проверки.

### DeliveryRepository.java

Интерфейс для доступа к данным доставок.

```java
public interface DeliveryRepository {
    List<Delivery> findAll() throws SQLException;
    void add(int dishId, int customerId,
             int quantity, String status) throws SQLException;
    boolean update(int id, int dishId, int customerId,
                   int quantity, String status) throws SQLException;
    boolean delete(int id) throws SQLException;
}
```

**Разбор:**

- `interface` — задаёт контракт, который должен реализовать другой класс.
- `findAll()` — возвращает все доставки.
- `add()` — добавляет доставку.
- `update()` — изменяет доставку.
- `delete()` — удаляет доставку.
- `List<Delivery>` — список объектов доставки.
- `boolean` — возвращает `true` или `false`.
- `void` — метод не возвращает значение.
- `throws SQLException` — сообщает, что возможна ошибка SQL.

**Для защиты:** интерфейс отделяет операции бизнес-логики от конкретной реализации PostgreSQL.

### SortStrategy.java

Общий интерфейс паттерна Strategy.

```java
public interface SortStrategy {
    String name();
    Comparator<Delivery> comparator();
}
```

- `name()` — возвращает название способа сортировки.
- `Comparator<Delivery>` — объект, определяющий порядок сравнения доставок.
- `comparator()` — возвращает алгоритм сортировки.

**Для защиты:** Strategy позволяет выбирать способ сортировки через общий интерфейс.

### ByIdStrategy.java

Реализация сортировки по ID.

```java
public Comparator<Delivery> comparator() {
    return Comparator.comparingInt(Delivery::id);
}
```

- `comparingInt()` — сравнивает объекты по целочисленному значению.
- `Delivery::id` — ссылка на метод получения ID.
- Сортировка происходит по возрастанию идентификатора.

Метод `name()` возвращает текст `"По ID"`.

### AttentionStrategy.java

Реализация сортировки по важности доставки.

Для статусов устанавливаются приоритеты:

| Статус | Приоритет |
|---|---|
| Новый | 0 |
| В пути | 1 |
| Доставлен | 2 |
| Другой | 3 |

Чем меньше значение, тем раньше доставка появляется в списке.

**Ключевые конструкции:**

- `switch` — выбирает приоритет по статусу.
- `Comparator.comparingInt()` — сравнивает приоритеты.
- `thenComparing()` — добавляет второе правило сортировки.
- `reversed()` — меняет порядок сравнения на обратный.
- `thenComparingInt(Delivery::id)` — использует ID при совпадении предыдущих критериев.

Внутри одного статуса доставки сначала сортируются по убыванию количества, а затем по возрастанию ID.

**Для защиты:** это вторая реализация Strategy. Новый алгоритм можно добавить отдельным классом без изменения существующих стратегий.

---

## 4.2. Application — бизнес-логика

### DeliveryService.java

Основной класс обработки доставок.

Получает зависимость через конструктор:

```java
private final DeliveryRepository repository;

public DeliveryService(DeliveryRepository repository) {
    this.repository = Objects.requireNonNull(repository);
}
```

- `private` — доступ только внутри класса.
- `final` — ссылку нельзя переназначить после инициализации.
- `Objects.requireNonNull()` — запрещает передавать `null`.
- Конструктор получает интерфейс, а не конкретный JDBC-класс.

Это пример **Dependency Injection** и принципа **DIP**.

**Метод `load()`**

```java
List<Delivery> result = new ArrayList<>();

for (Delivery d : repository.findAll()) {
    if (term.isEmpty() || d.matches(term)) {
        result.add(d);
    }
}

result.sort(strategy.comparator());
```

- `ArrayList` — реализация коллекции List.
- `for-each` — перебор доставок.
- `matches()` — проверка поискового запроса.
- `add()` — добавление объекта в список.
- `sort()` — сортировка списка.
- `strategy.comparator()` — получение выбранного алгоритма сортировки.

**Метод `summarize()`**

Вычисляет статистику по списку доставок.

```java
Map<String, Integer> byStatus = new LinkedHashMap<>();
Set<String> restaurants = new HashSet<>();
int delivered = 0;
```

- `Map` — хранит пары «статус → количество».
- `LinkedHashMap` — сохраняет порядок добавления ключей.
- `Set` — хранит уникальные рестораны.
- `HashSet` — не допускает повторения одинаковых элементов.
- `delivered` — счётчик выполненных доставок.

```java
byStatus.merge(d.status(), 1, Integer::sum);
restaurants.add(d.restaurant());

if (d.isDelivered()) {
    delivered++;
}
```

- `merge()` — создаёт счётчик статуса или увеличивает существующий.
- `Integer::sum` — ссылка на метод сложения чисел.
- `restaurants.add()` — добавляет название ресторана во множество.
- `delivered++` — увеличивает счётчик на единицу.

В конце возвращается новый `DeliverySummary`.

**Методы `add()`, `edit()`, `delete()`**

Осуществляют бизнес-операции через Repository. Перед передачей данных проверяются ID, количество и допустимые статусы.

`validate()` выбрасывает `IllegalArgumentException`, если данные некорректны.

### DeliverySummary.java

Компактный `record` для хранения рассчитанной статистики.

```java
public record DeliverySummary(
    int total,
    int delivered,
    Set<String> restaurants,
    Map<String, Integer> byStatus
) {}
```

Он не выполняет расчёты самостоятельно — их делает `DeliveryService`.

**Для защиты:** класс нужен для передачи связанных показателей от бизнес-логики к интерфейсу. Это помогает разделить ответственность.

### LoadDeliveriesTask.java

Отдельный класс многопоточной задачи.

```java
public class LoadDeliveriesTask implements Runnable {
    private final Runnable loadAction;

    public LoadDeliveriesTask(Runnable loadAction) {
        this.loadAction = loadAction;
    }

    @Override
    public void run() {
        System.out.println(
            "Загрузка выполняется в потоке: " +
            Thread.currentThread().getName()
        );

        loadAction.run();
    }
}
```

**Разбор:**

- `implements Runnable` — реализация интерфейса задачи.
- `loadAction` — переданное действие.
- `@Override` — переопределение метода интерфейса.
- `run()` — работа, выполняемая потоком.
- `Thread.currentThread()` — получение текущего потока.
- `getName()` — получение его имени.
- `loadAction.run()` — выполнение действия, полученного через конструктор.

Для запуска используется `new Thread(task)` и `thread.start()`.

**Для защиты:** работа с PostgreSQL выполняется в фоновом потоке, а не в потоке графического интерфейса.

---

## 4.3. Infrastructure — база данных

### DBConnection.java

Создаёт соединение с PostgreSQL.

Основной вызов:

```java
DriverManager.getConnection(url, user, password);
```

- `DriverManager` — компонент JDBC для получения соединений.
- `Connection` — объект подключения к базе.
- `System.getenv()` — получение переменных окружения.
- `DB_URL` — адрес базы.
- `DB_USER` — пользователь PostgreSQL.
- `DB_PASSWORD` — пароль.

В репозитории пароль не хранится.

Метод `getConnection()` создаёт подключение, а при отсутствии пароля выбрасывает `SQLException`.

### JdbcDeliveryRepository.java

Реализует `DeliveryRepository` с помощью SQL-запросов.

```java
public class JdbcDeliveryRepository
        implements DeliveryRepository
```

**Чтение: `findAll()`**

Использует `SELECT` с `JOIN`, чтобы объединить:

- `deliveries` — доставки;
- `dishes` — блюда;
- `customers` — клиенты;
- `restaurants` — рестораны.

`JOIN` соединяет строки связанных таблиц по ключам.

**Основные конструкции JDBC:**

- `Connection` — соединение с БД.
- `PreparedStatement` — подготовленный SQL-запрос.
- `ResultSet` — результат SELECT.
- `executeQuery()` — выполнение запроса, возвращающего таблицу результатов.
- `rs.next()` — переход к следующей строке.
- `getInt()` и `getString()` — получение значений столбцов.
- `try-with-resources` — автоматическое закрытие соединения, запроса и результата.

**Добавление: `add()`**

Использует `INSERT INTO deliveries`.

Методы `setInt()` и `setString()` подставляют параметры в SQL-запрос вместо символов `?`.

**Изменение: `update()`**

Использует SQL `UPDATE ... WHERE id=?`.

`executeUpdate() > 0` означает, что была изменена хотя бы одна строка.

**Удаление: `delete()`**

Использует SQL `DELETE FROM deliveries WHERE id=?`.

**Для защиты:** JDBC позволяет программе взаимодействовать с PostgreSQL через Java. PreparedStatement отделяет параметры от SQL-кода и снижает риск SQL-инъекций.

---

## 4.4. Presentation — графический интерфейс

### Main.java

Точка входа в приложение.

```java
public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
        DeliveryService service =
            new DeliveryService(new JdbcDeliveryRepository());

        Dashboard dashboard = new Dashboard(service);
        dashboard.setVisible(true);
    });
}
```

- `main()` — метод, с которого начинается запуск программы.
- `static` — метод вызывается без создания объекта Main.
- `SwingUtilities.invokeLater()` — выполнение создания интерфейса в EDT.
- `new JdbcDeliveryRepository()` — создание JDBC-реализации Repository.
- `new DeliveryService(...)` — передача зависимости через конструктор.
- `new Dashboard(service)` — создание главного окна.
- `setVisible(true)` — отображение окна.

### Dashboard.java

Главное окно программы.

Наследуется от `JFrame`:

```java
public class Dashboard extends JFrame
```

Содержит меню, статистику, таблицу, поиск и кнопки.

**Используемые компоненты:**

- `JFrame` — основное окно.
- `JPanel` — контейнер.
- `JLabel` — текстовая надпись.
- `JButton` — кнопка.
- `JTextField` — поле поиска.
- `JComboBox` — выпадающий список сортировки.
- `JTable` — таблица доставок.
- `JScrollPane` — прокручиваемая область.
- `DefaultTableModel` — модель данных таблицы.

**Layout Managers:**

- `BorderLayout` — размещение сверху, снизу, слева, справа и в центре.
- `GridLayout` — размещение компонентов в сетке.
- `FlowLayout` — последовательное размещение компонентов.
- `BoxLayout` — расположение компонентов по оси.
- `CardLayout` — переключение между страницами Dashboard и Components.

Обработчики:

```java
add.addActionListener(e -> controller.add());
edit.addActionListener(e -> controller.edit());
delete.addActionListener(e -> controller.delete());
refresh.addActionListener(e -> controller.load());
```

`addActionListener()` связывает нажатие кнопки с методом контроллера.

### DeliveryController.java

Связывает GUI с `DeliveryService` и управляет действиями пользователя.

**Метод `load()`**

1. Получает текст поиска и выбранную стратегию.
2. Создаёт объект `LoadDeliveriesTask`.
3. Создаёт отдельный поток `delivery-db-loader`.
4. Загружает доставки через `service.load()`.
5. Рассчитывает статистику через `service.summarize()`.
6. Обновляет таблицу и карточки статистики через `SwingUtilities.invokeLater()`.

`AtomicLong requestNumber` помогает игнорировать результаты устаревших запросов загрузки.

**Методы `add()` и `edit()`**

Открывают форму доставки через `showForm()`.

**Метод `delete()`**

Получает выбранный ID и запрашивает подтверждение удаления.

**Метод `selectedId()`**

Получает ID из выбранной строки таблицы.

`convertRowIndexToModel()` учитывает возможную перестановку строк при сортировке JTable.

**Метод `showForm()`**

Создаёт поля ID блюда, ID клиента, количества и статуса. Проверяет введённые значения и запускает соответствующую операцию.

**Метод `runWrite()`**

Создаёт фоновый поток `delivery-db-write` для добавления, изменения или удаления записи.

После выполнения операции вызывает обновление списка доставок.

**Важные конструкции:**

- `AtomicLong` — потокобезопасный счётчик.
- `Runnable` — задача для фонового потока.
- `Thread.start()` — запуск отдельного потока.
- `SwingUtilities.invokeLater()` — безопасное обновление Swing.
- `try/catch` — обработка ошибок.
- `JOptionPane` — диалоговые окна.
- `@FunctionalInterface DatabaseWrite` — интерфейс, представляющий операцию записи в БД.

### ComponentsPanel.java

Дополнительная страница для демонстрации Swing-компонентов.

В ней используются `JComboBox`, `JCheckBox`, `JRadioButton`, `ButtonGroup`, `JSpinner`, `JTextArea`, `JProgressBar` и `JTabbedPane`.

- `ButtonGroup` — позволяет выбрать только один вариант оплаты.
- `SpinnerNumberModel(1, 1, 100, 1)` — задаёт числовой диапазон от 1 до 100 с шагом 1.
- `submitData()` — считывает значения формы и показывает их через JOptionPane.
- Кнопки прогресса увеличивают значение на 20 или сбрасывают его в ноль.

Эта страница демонстрирует компоненты GUI. Её форма не записывает данные в PostgreSQL.

### AppStyle.java

Отвечает за единое оформление интерфейса.

Содержит константы цветов и шрифтов, а также методы:

`stylePanel()`, `styleTitle()`, `styleLabel()`, `styleButton()`, `styleSideButton()`, `styleCard()`, `styleTable()`, `styleField()`, `styleCombo()`, `styleCheck()`, `styleRadio()`, `styleSpinner()`, `styleTextArea()`, `styleProgress()`, `styleTabs()` и `styleScroll()`.

Большинство методов являются `static`, поэтому их можно вызывать через имя класса без создания `AppStyle`.

**Для защиты:** централизованный класс оформления позволяет избежать повторения одинаковых настроек интерфейса.

---

# 5. Коллекции Java

| Коллекция | Где используется | Назначение |
|---|---|---|
| `List<Delivery>` | DeliveryService | Список, поиск и сортировка доставок |
| `Map<String, Integer>` | DeliveryService | Подсчёт количества доставок по статусам |
| `Set<String>` | DeliveryService | Получение уникальных ресторанов |

Разница между коллекциями:

- **List** хранит последовательность и допускает повторы.
- **Map** хранит соответствия ключей и значений.
- **Set** хранит уникальные элементы.

Все три коллекции участвуют в реальной бизнес-логике приложения.

# 6. SOLID

| Принцип | Пример в проекте |
|---|---|
| **S — Single Responsibility** | DeliveryService обрабатывает бизнес-операции, JdbcDeliveryRepository работает с SQL, AppStyle отвечает за оформление |
| **O — Open/Closed** | Можно создать новую реализацию SortStrategy для другого способа сортировки |
| **L — Liskov Substitution** | Реализации SortStrategy можно подставлять вместо интерфейса |
| **I — Interface Segregation** | Используются небольшие специализированные интерфейсы, например SortStrategy |
| **D — Dependency Inversion** | DeliveryService получает DeliveryRepository через конструктор |

# 7. Паттерн Strategy

В проекте используется поведенческий паттерн **Strategy**.

Он позволяет выбирать между алгоритмами сортировки, представленными отдельными классами:

- `ByIdStrategy` — сортирует по ID.
- `AttentionStrategy` — сортирует по важности доставки.

Оба класса реализуют `SortStrategy`.

Преимущество: алгоритм сортировки можно заменить без переписывания основного метода загрузки в DeliveryService.

# 8. Многопоточность

Многопоточность нужна для выполнения SQL-операций без блокировки интерфейса Swing.

Используются два типа задач:

| Поток | Назначение |
|---|---|
| `delivery-db-loader` | Получение и обработка доставок |
| `delivery-db-write` | Добавление, изменение и удаление записей |

Каждая операция создаёт отдельный объект Thread.

После завершения запроса изменение интерфейса выполняется через EDT.

**Разница между `start()` и `run()`:**

`start()` запускает выполнение в новом потоке, а прямой вызов `run()` выполняет метод в текущем потоке.

# 9. PostgreSQL и SQL

В базе используются четыре таблицы:

| Таблица | Назначение |
|---|---|
| `restaurants` | Рестораны |
| `dishes` | Блюда и цены |
| `customers` | Клиенты |
| `deliveries` | Доставки |

Таблицы связаны внешними ключами.

В `sql/schema.sql` находятся команды создания таблиц. Скрипт предназначен для новой пустой базы и не содержит тестовых записей.

# 10. Установка и запуск

## Требования

- JDK 21
- Maven
- PostgreSQL
- IntelliJ IDEA или другая IDE с поддержкой Java

## Настройка PostgreSQL

Создайте базу данных:

```sql
CREATE DATABASE food_delivery;
```

Выполните содержимое `sql/schema.sql` внутри созданной базы.

Для работы приложения необходимо добавить рестораны, блюда и клиентов, поскольку при создании новой базы таблицы изначально пустые.

## Настройка подключения

Приложение использует переменные окружения:

```dotenv
DB_URL=jdbc:postgresql://localhost:5432/food_delivery
DB_USER=postgres
DB_PASSWORD=your_password
```

В IntelliJ IDEA откройте **Run → Edit Configurations → Main → Environment variables** и укажите эти значения либо подключите `.env` через поддерживаемый механизм импорта.

Пароль нельзя загружать в GitHub. Файл `.env` исключён через `.gitignore`.

## Запуск

Откройте Maven-проект в IntelliJ IDEA, дождитесь установки зависимости PostgreSQL JDBC и запустите:

```text
com.fooddelivery.presentation.Main
```

После запуска появится окно FoodDelivery Management.

# 11. Демонстрация проекта на защите

Рекомендуемый порядок:

1. Запустить приложение и показать таблицу доставок.
2. Продемонстрировать поиск и переключение Strategy.
3. Показать статистику, рассчитанную через List, Map и Set.
4. Добавить новую доставку через Add.
5. Изменить доставку через Edit.
6. Удалить запись через Delete.
7. Показать в консоли запуск фоновых потоков.
8. Открыть страницу Components.
9. Показать архитектуру в IntelliJ IDEA.
10. Открыть GitHub-репозиторий.

# 12. Краткие ответы на вопросы преподавателя

**Что такое CRUD?**  
Create, Read, Update, Delete — четыре базовые операции работы с данными.

**Что такое JDBC?**  
API Java для взаимодействия с реляционными базами данных.

**Зачем нужен Repository?**  
Чтобы отделить бизнес-логику от конкретных SQL-запросов.

**Зачем нужен DeliverySummary?**  
Для передачи рассчитанных показателей статистики между слоями программы.

**Зачем нужен Runnable?**  
Для описания работы, которая может выполняться в отдельном потоке.

**Почему используется SwingUtilities.invokeLater()?**  
Потому что изменения Swing-компонентов нужно выполнять в потоке EDT.

**Что такое Strategy?**  
Паттерн, позволяющий заменять алгоритм через общий интерфейс.

**Зачем нужны List, Map и Set?**  
Для хранения списка доставок, подсчёта статистики и определения уникальных ресторанов.

**Зачем нужен SOLID?**  
Чтобы уменьшить связанность кода, разделить обязанности и упростить расширение и сопровождение проекта.

**Что такое Maven?**  
Инструмент управления сборкой и зависимостями Java-проекта. Здесь Maven подключает PostgreSQL JDBC Driver.

# 13. Вывод

FoodDelivery объединяет графический интерфейс Java Swing, PostgreSQL, JDBC, CRUD, коллекции, многопоточность, SOLID и паттерн Strategy.

Разделение проекта на слои позволяет сохранить бизнес-логику отдельно от интерфейса и базы данных, а фоновые потоки позволяют выполнять SQL-операции, не блокируя работу пользователя.

Проект демонстрирует практическое применение объектно-ориентированного программирования Java.
