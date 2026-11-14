# Лабораторная работа 7

Работа с реляционной базой данных средствами JDBC. 8 академических часов.
JDK 25, IntelliJ IDEA, Maven, H2 2.3.232, JUnit 5.11.4.

## Задача

Реализовать JDBC-доступ к заказам предприятия: создать заказ, найти по id,
получить все заказы, изменить описание и сумму, удалить, выбрать заказы клиента
и вывести данные заказа с именем клиента через JOIN.
Две таблицы связаны внешним ключом: customers (1) → orders (много).

## Девять TODO

1. `Database.openConnection()` — DriverManager.getConnection(url, user, password).
   Новый открытый Connection на каждый вызов; закрывает его вызывающий DAO.
2. `JdbcOrderDao.mapRow(ResultSet)` — создать Order из текущей строки.
   Поля: id, customer_id, order_date, description, total_amount.
   Дату читайте через getObject("order_date", LocalDate.class).
   Не вызывайте здесь next и close.
3. `create(customerId, date, description, amount)` — INSERT через PreparedStatement;
   RETURN_GENERATED_KEYS; executeUpdate; получить id через getGeneratedKeys.
   Вернуть Order с сгенерированным id и переданными данными.
4. `findById(id)` — SELECT WHERE id = ?, Optional<Order> или Optional.empty().
5. `findAll()` — SELECT всех заказов, ORDER BY id по возрастанию.
6. `update(id, description, amount)` — UPDATE только описания и суммы WHERE id = ?;
   true, если изменена одна строка; false, если строки нет.
7. `deleteById(id)` — DELETE WHERE id = ?; true при удалении одной строки, иначе false.
8. `findByCustomer(customerId)` — SELECT WHERE customer_id = ? ORDER BY id;
   для клиента без заказов или неизвестного положительного id — пустой список.
9. `findAllDetails()` — один INNER JOIN orders o и customers c по внешнему ключу,
   ORDER BY o.id. Поля OrderDetails: id, customer_name, order_date, description,
   total_amount. Имя клиента в SQL имеет псевдоним customer_name.

В findById, findAll и findByCustomer используйте mapRow.
Все SQL-запросы DAO выполняйте через PreparedStatement, включая запросы без параметров.
Внешние значения передаются через setLong/setObject/setString/setDouble, не через
конкатенацию SQL. Параметры нумеруются с 1. Схему, клиентов и запросы инициализатора
не изменяйте: его Statement выполняет только готовый статический SQL из ресурсов.

## Контракты

- id и customerId > 0; date не null; description не null/blank, длина <= 200.
  Регистр, пробелы, кириллица и апострофы в корректном описании сохраняются.
- amount — конечный double >= 0. Ноль разрешён. В учебной схеме DOUBLE PRECISION:
  округления нет. Для точных денежных расчётов обычно используют DECIMAL/BigDecimal;
  замена типов не входит в эту работу.
- Checks уже готовы и вызываются до TODO; проверки аргументов дают IllegalArgumentException.
- Отсутствующий положительный id при чтении — empty; update/delete — false.
  Несуществующий customerId при создании нарушает FK и даёт SQLException.
- SQLException не подавлять и не превращать в false/пустой список. Он отличается
  от корректного результата «не найдено». На UI-границе его обрабатывают готовые mains.
- Каждый метод DAO открывает собственный Connection и закрывает его вместе с
  PreparedStatement и ResultSet через try-with-resources при успехе и исключении.
  ResultSet ключей INSERT также закрывается. DAO не хранит живой Connection.
- Mapping не выполняет SQL. Списки содержат все строки в порядке id, не null.
  findAllDetails выполняет один JOIN, а не отдельный запрос клиента для каждого заказа.
- Используется autoCommit=true по умолчанию: одна изменяющая SQL-команда фиксируется
  самостоятельно. Многооперационные транзакции, Spring, ORM и connection pool не требуются.

## Готовая БД

Сервер, Docker и отдельный SQL-клиент не нужны. H2 запускается внутри Java-процесса.
`src/main/resources/schema.sql` создаёт таблицы, `customers.sql` добавляет клиентов
1 — Альфа, 2 — Бета, 3 — Гамма. DatabaseInitializer уже готов. Повторная инициализация
не удаляет заказы. Стартовая таблица orders пустая; id генерирует БД, не max(id)+1.
Пропуски identity после удаления или ошибки допустимы; не ожидайте постоянных id.

Демонстрация: `jdbc:h2:./data/lab07`, user `sa`, пустой пароль — только локальная учебная БД.
Файл `data/lab07.mv.db` хранится между запусками и исключён из Git.
Одинаковый относительный URL указывает на одну БД только при одинаковой рабочей папке.
Не запускайте mains одновременно: один embedded-файл может быть заблокирован процессом.

## Выполнение в IntelliJ IDEA

1. Get from VCS / File → New → Project from Version Control, или распакуйте архив
   и откройте папку с pom.xml через File → Open. Trust Project.
2. Project Structure → JDK 25; дождитесь Maven-импорта / Load Maven Changes.
3. Реализуйте только 9 TODO. Сигнатуры, ready-классы, ресурсы SQL, pom.xml и тесты сохраняются.
4. Запускайте группы тестов зелёным треугольником. Все тесты: правый клик src/test/java
   → Run. Решение должно проходить 54 тестовых сценария на настоящей H2.
5. Запустите Application.main. Working directory — корень проекта ($PROJECT_DIR$).
   На новой БД: заказов до и после 0; создаются 2 заказа, сумма первого после update 1250;
   JOIN показывает Альфа/Бета; чужой customerId даёт ожидаемый отказ FK;
   delete второго — true, повторно — false. Созданные в этом запуске заказы удаляются.
6. Проверьте сохранение: отдельно запустите SaveOrder.main, дождитесь завершения,
   затем ShowOrders.main. Заказ «Проверка сохранения» на 75 должен остаться в БД.
   Каждый SaveOrder создаёт ещё одну запись. Application сохраняет существовавшие заказы.
7. Сохраните код через Commit → Git Log → Git → Manage Remotes → Git → Push в свой
   публичный репозиторий. Для архива сначала Enable Version Control Integration → Git.
   Не включайте target, .idea и файлы БД data. SQL-ресурсы из src включить обязательно.

Скелет и его тесты компилируются; проверки неготовых методов падают на TODO — это ожидаемо.
Подробный порядок, SQL-подсказки и разбор JDBC — в методических указаниях.
