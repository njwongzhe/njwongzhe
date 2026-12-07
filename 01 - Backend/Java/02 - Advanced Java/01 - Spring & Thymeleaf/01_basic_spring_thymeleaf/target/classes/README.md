# Thymeleaf & Resources Guide (`src/main/resources`)

<br />

## 1.0 - Resources Directory Structure

```text
src/main/resources/
├── application.properties                   # Spring Boot config (port, Thymeleaf cache, message encoding).
├── messages.properties                      # Externalized text strings read via #{...} expressions.
└── templates/                               # Thymeleaf server-side HTML templates resolved by ViewResolver.
    ├── index.html                           # Default root welcome page (mapped to GET /).
    ├── fragments/                           # Reusable UI template fragments shared via ~{...}.
    │   └── sample.html
    ├── 01_routing_flow/
    │   ├── 01_get_routing.html
    │   └── 02_post_routing.html
    └── 02_thymeleaf_template/
        ├── 01_standard_expressions/
        │   ├── 01_variable_expressions.html
        │   ├── 02_selection_expressions.html
        │   ├── 03_link_url_expressions.html
        │   ├── 04_message_expressions.html
        │   └── 05_fragment_expressions.html
        ├── 02_template_attributes/
        │   ├── 01_html_attributes.html
        │   ├── 02_text_attributes.html
        │   ├── 03_attr_manipulation.html
        │   ├── 04_local_variables.html
        │   ├── 05_conditional_attributes.html
        │   ├── 06_iteration_attribute.html
        │   ├── 07_form_attributes.html
        │   └── 08_fragment_attributes.html
        └── 03_expression_utility_objects/
            ├── 01_strings_and_objects.html
            ├── 02_numbers_and_aggregates.html
            ├── 03_collections_and_arrays.html
            └── 04_dates_and_temporals.html
```

<br />

## 2.0 - Standard Expressions

- `${...}` : Reads Spring `Model` attributes, invokes built-in utility objects (`#lists`, `#strings`), or interpolates text inside `|...|`.
```html
<p th:text="${title}"></p>
<p th:text="${#lists.size(items)}"></p>
<p th:text="|Count: ${#lists.size(items)}|"></p>
```

- `*{...}` : Evaluates properties relative to the nearest enclosing `th:object="${...}"` (`th:object` must use `${...}` in Spring).
```html
<div th:object="${item}">
    <p th:text="*{name}"></p>
</div>
```

- `@{...}` : Generates context-aware URLs with optional query parameters `(k=v)` or `{path}` variables.
```html
<a th:href="@{/routing/get(userName='Alice')}">Query Link</a>
<a th:href="@{/expressions/url/{id}(id=${sampleId})}">Path Link</a>
```

- `#{...}` : Resolves externalized text keys and `{0}` placeholders from `messages.properties`.
```html
<p th:text="#{msg.welcome}"></p>
<p th:text="#{msg.greeting('Alice', 'Spring')}"></p>
```

- `~{...}` : References a `th:fragment` block in another template or `this` file.
```html
<div th:replace="~{fragments/sample :: greetingBox('Hi')}"></div>
```

<br />

## 3.0 - Template Attributes

### 3.1 - Standard HTML Attribute Overrides

- `th:href` / `th:value` / `th:style` : Keeps static attributes for offline preview and overwrites them at runtime.
```html
<a href="/fallback" th:href="${targetUrl}">Link</a>
<input type="text" value="Static" th:value="${inputValue}"/>
<p style="color: gray;" th:style="${textColor}">Styled</p>
```

- `th:disabled` / `th:checked` : Renders boolean HTML attributes when `true`, or omits them completely when `false`.
```html
<button th:disabled="${isDisabled}">Button</button>
<input type="checkbox" th:checked="${isChecked}"/>
```

<br />

### 3.2 - Content, Attributes & Local Variables

- `th:text` : Replaces inner tag text and escapes HTML characters (`<`, `>`) to prevent XSS.
```html
<p th:text="${safeText}">Placeholder</p>
```

- `th:utext` : Replaces inner tag content with unescaped raw HTML markup.
```html
<p th:utext="${rawHtml}">Placeholder</p>
```

- `th:attr` : Sets one or more arbitrary or custom `data-*` attributes at once.
```html
<p th:attr="title=${tooltipText}, data-demo='active'">Hover</p>
```

- `th:attrprepend` / `th:attrappend` : Inserts a dynamic value before or after an existing static attribute value.
```html
<p class="base" th:attrprepend="class=${extraClass + ' '}">Prepended</p>
<p class="base" th:attrappend="class=${' ' + extraClass}">Appended</p>
```

- `th:classappend` : Appends a CSS class with an automatic separating space.
```html
<p class="base" th:classappend="${extraClass}">Auto-spaced class</p>
```

- `th:with` : Declares scoped local variables visible only inside the host tag and its children.
```html
<div th:with="itemName=${sampleItem.name}">
    <p th:text="${itemName}"></p>
</div>
```

<br />

### 3.3 - Control Flow & Iteration

- `th:if` / `th:unless` : Includes the element when `true` (`th:if`) or `false` (`th:unless`), otherwise removes it from the DOM.
```html
<p th:if="${isVisible}">Shown when true</p>
<p th:unless="${isHidden}">Shown when false</p>
```

- `th:switch` / `th:case` : Renders only the first matching `th:case` branch (`*` is the default fallback).
```html
<div th:switch="${role}">
    <p th:case="'ADMIN'">Admin</p>
    <p th:case="*">Guest</p>
</div>
```

- `th:each` : Repeats the host tag for each collection element; optional `stat` provides `index`, `count`, `size`, `first`, and `last`.
```html
<ul>
    <li th:each="item, stat : ${items}" th:text="|${stat.count}. ${item.name}|">Item</li>
</ul>
```

<br />

### 3.4 - Forms & Validation

- `th:action` & `th:object` : Sets the form submission URL and binds the form to a `Model` command object.
```html
<form th:action="@{/attributes/form}" th:object="${item}" method="post">
    ...
</form>
```

- `th:field` : Generates `id`, `name`, and `value` from `th:object`, preserving user input on validation errors.
```html
<input type="text" th:field="*{name}"/>
```

- `th:errors` & `#fields.hasErrors` : Renders Jakarta Bean Validation error messages for the bound field.
```html
<span th:if="${#fields.hasErrors('name')}" th:errors="*{name}"></span>
```

<br />

### 3.5 - Fragments & Prototype Cleanup

- `th:fragment` : Marks an HTML block as a reusable fragment with optional parameters.
```html
<div th:fragment="banner(label)">
    <p th:text="${label}"></p>
</div>
```

- `th:insert` : Keeps the outer host tag and inserts the fragment markup inside it.
```html
<div th:insert="~{this :: banner('Inserted')}"></div>
```

- `th:replace` : Deletes the outer host tag and replaces it with the fragment markup itself.
```html
<div th:replace="~{this :: banner('Replaced')}"></div>
```

- `th:remove` : Removes static prototype markup at runtime (`all`, `tag`, `body`, or `all-but-first`).
```html
<div th:remove="all"><p>Removed completely</p></div>
<div th:remove="tag"><p>Wrapper removed, child kept</p></div>
<div th:remove="body"><p>Child removed, wrapper kept</p></div>
<ul th:remove="all-but-first">
    <li>Kept</li>
    <li>Removed</li>
</ul>
```

<br />

## 4.0 - Expression Utility Objects

### 4.1 - `#strings`, `#objects` & `#bools`

- `#strings.trim(str)` / `#strings.toUpperCase(str)` / `#strings.toLowerCase(str)` : Strips leading/trailing whitespace and converts string case.
```html
<p th:text="${#strings.trim(rawText)}"></p>
<p th:text="${#strings.toUpperCase(rawText)}"></p>
<p th:text="${#strings.toLowerCase(rawText)}"></p>
```

- `#strings.length(str)` / `#strings.contains(str, fragment)` / `#strings.replace(str, target, replacement)` : Inspects string length, substring presence, and performs replacement.
```html
<p th:text="${#strings.length(rawText)}"></p>
<p th:text="${#strings.contains(rawText, 'Boot')}"></p>
<p th:text="${#strings.replace(rawText, 'Spring Boot', 'Spring Web MVC')}"></p>
```

- `#strings.defaultString(str, defaultStr)` : Returns `defaultStr` when `str` is `null`.
```html
<p th:text="${#strings.defaultString(nullableValue, 'Fallback String')}"></p>
```

- `#objects.nullSafe(obj, defaultObj)` : Returns `defaultObj` when `obj` is `null` (works for any object type).
```html
<p th:text="${#objects.nullSafe(nullableValue, 'Default Object Value')}"></p>
```

- `#bools.isTrue(val)` / `#bools.arrayAnd(array)` / `#bools.arrayOr(array)` : Evaluates boolean truthiness and array-wide `AND` / `OR` checks.
```html
<p th:text="${#bools.isTrue(isReady)}"></p>
<p th:text="${#bools.arrayAnd(flags)}"></p>
<p th:text="${#bools.arrayOr(flags)}"></p>
```

<br />

### 4.2 - `#numbers` & `#aggregates`

- `#numbers.formatDecimal(num, minInt, thousandsType, decimals, decimalType)` : Formats a number with fixed decimal digits and separator styles (`'COMMA'`, `'POINT'`).
```html
<p th:text="${#numbers.formatDecimal(price, 1, 'COMMA', 2, 'POINT')}"></p>
```

- `#numbers.formatInteger(num, minInt, thousandsType)` : Formats an integer with minimum digits and optional thousands separator.
```html
<p th:text="${#numbers.formatInteger(price, 5, 'COMMA')}"></p>
```

- `#numbers.formatCurrency(num)` / `#numbers.formatPercent(num, minInt, decimals)` : Formats currency and percentages according to the active `Locale`.
```html
<p th:text="${#numbers.formatCurrency(price)}"></p>
<p th:text="${#numbers.formatPercent(ratio, 1, 1)}"></p>
```

- `#numbers.sequence(from, to)` : Generates an inclusive integer sequence (commonly paired with `th:each`).
```html
<li th:each="n : ${#numbers.sequence(1, 3)}" th:text="|Step ${n}|"></li>
```

- `#aggregates.sum(collection)` / `#aggregates.avg(collection)` : Computes the sum and average of numeric collections or arrays.
```html
<p th:text="${#aggregates.sum(scores)}"></p>
<p th:text="${#aggregates.avg(scores)}"></p>
```

<br />

### 4.3 - `#lists`, `#sets`, `#maps` & `#arrays`

- `#lists.size(list)` / `#lists.isEmpty(list)` / `#lists.contains(list, element)` / `#lists.sort(list)` : Inspects `List` size/emptiness/membership and returns a sorted copy.
```html
<p th:text="${#lists.size(items)}"></p>
<p th:text="${#lists.isEmpty(items)}"></p>
<p th:text="${#lists.contains(tags, 'Java')}"></p>
<p th:text="${#lists.sort(tags)}"></p>
```

- `#sets.size(set)` / `#sets.contains(set, element)` : Checks `Set` size and element membership.
```html
<p th:text="${#sets.size(uniqueRoles)}"></p>
<p th:text="${#sets.contains(uniqueRoles, 'ADMIN')}"></p>
```

- `#maps.size(map)` / `#maps.containsKey(map, key)` : Checks `Map` entry count and key existence.
```html
<p th:text="${#maps.size(roleLabels)}"></p>
<p th:text="${#maps.containsKey(roleLabels, 'STUDENT')}"></p>
```

- `#arrays.length(array)` / `#arrays.contains(array, element)` : Checks Java array length and element membership.
```html
<p th:text="${#arrays.length(codes)}"></p>
<p th:text="${#arrays.contains(codes, 'CS202')}"></p>
```

<br />

### 4.4 - `#temporals` & `#dates`

- `#temporals.format(temporal, pattern)` : Formats `java.time.*` objects (`LocalDate`, `LocalDateTime`) with a `DateTimeFormatter` pattern.
```html
<p th:text="${#temporals.format(today, 'yyyy-MM-dd')}"></p>
<p th:text="${#temporals.format(nowDateTime, 'dd MMM yyyy HH:mm')}"></p>
```

- `#temporals.year(temporal)` / `#temporals.monthName(temporal)` / `#temporals.dayOfWeekName(temporal)` : Extracts year, month name, and weekday name from `java.time.*` objects.
```html
<p th:text="${#temporals.year(today)}"></p>
<p th:text="${#temporals.monthName(today)}"></p>
<p th:text="${#temporals.dayOfWeekName(today)}"></p>
```

- `#dates.format(date, pattern)` / `#dates.year(date)` / `#dates.createNow()` : Formats legacy `java.util.Date` instances, extracts the year, or creates the current `Date`.
```html
<p th:text="${#dates.format(legacyDate, 'yyyy-MM-dd HH:mm:ss')}"></p>
<p th:text="${#dates.year(#dates.createNow())}"></p>
```
