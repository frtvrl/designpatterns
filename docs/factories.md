# Choosing a factory in Java 25

| Example | Where does the choice live? | What changes when a variant is added? |
| --- | --- | --- |
| [Simple Factory](../src/main/java/com/vural/simplefactory/ShapeFactory.java) | One exhaustive switch maps a shape type to a product. | Add a shape, an enum constant and a switch arm. The compiler checks the switch. |
| [Factory Method](../src/main/java/com/vural/factorymethod/dialog/Dialog.java) | A subclass supplies the button used by the shared rendering workflow. | Add a button and a dialog, then expose the option in the launcher. |
| [Abstract Factory](../src/main/java/com/vural/abstractfactory/factories/GUIFactory.java) | An injected factory creates a matching button and checkbox. | A new platform adds a factory and two products. A new product kind changes every factory. |

The two UI launchers select implementations at startup. Follow the calls after
selection to see the distinction. `Dialog.renderWindow()` calls an overridable
creation method. [Application](../src/main/java/com/vural/abstractfactory/Application.java)
asks one factory for both products and keeps them for later repaints.

## Run from the repository root

```sh
./mvnw -Djava.awt.headless=true clean verify
java -cp target/classes com.vural.simplefactory.SimpleFactoryDemo
java -cp target/classes com.vural.factorymethod.FactoryMethodDemo html
java -cp target/classes com.vural.abstractfactory.AbstractFactoryDemo macos
java -cp target/classes com.vural.abstractfactory.AbstractFactoryDemo windows
```

The two UI launchers require exactly one argument. Names are stripped of
surrounding whitespace and normalized with `Locale.ROOT`. Null, blank and
unsupported choices throw `IllegalArgumentException`. The host OS never
selects a fallback. The macOS and Windows examples print product names and
run on any host.

## Swing on a desktop or virtual display

```sh
java -cp target/classes com.vural.factorymethod.FactoryMethodDemo swing
./mvnw -Dtest=SwingWindowIT test
```

Selecting Swing and constructing the product need no display. Rendering in
headless mode throws `IllegalStateException` with a hint to use HTML. With a
display, rendering schedules window creation on the Swing event dispatch
thread. [SwingWindowIT](../src/test/java/com/vural/SwingWindowIT.java) runs
separately from the default suite. It clicks the single visible button and
checks that the frame is disposed. The JVM stays available to other windows.

## Simple Factory

[ShapeFactory](../src/main/java/com/vural/simplefactory/ShapeFactory.java)
parses external names once and switches on a closed set of types. Adding a
shape changes the enum and the switch. This is a small cost when the set is stable.

```mermaid
classDiagram
    direction TB
    class ShapeType {
        <<enumeration>>
        CIRCLE
        RECTANGLE
        SQUARE
    }
    class ShapeFactory {
        +getShape(String name) Shape
        +create(ShapeType type) Shape
    }
    class Shape {
        <<interface>>
        +draw()
    }
    ShapeFactory ..> ShapeType : selects by
    ShapeFactory ..> Shape : returns
    Shape <|.. Circle
    Shape <|.. Rectangle
    Shape <|.. Square
```

## Factory Method

[Dialog](../src/main/java/com/vural/factorymethod/dialog/Dialog.java) owns
the final rendering method. Each subclass overrides only the creation step.
The chosen button decides how to render itself.

```mermaid
classDiagram
    direction TB
    class Dialog {
        <<abstract>>
        +renderWindow()
        +createButton() Button*
    }
    class Button {
        <<interface>>
        +render()
    }
    Dialog <|-- HtmlDialog
    Dialog <|-- SwingDialog
    Dialog ..> Button : renders
    HtmlDialog ..> HtmlButton : creates
    SwingDialog ..> SwingButton : creates
    Button <|.. HtmlButton
    Button <|.. SwingButton
```

## Abstract Factory

[Application](../src/main/java/com/vural/abstractfactory/Application.java)
receives a factory at construction and keeps both products for repainting.
The diagram shows the interfaces the application knows. The concrete pairs
are listed below it.

```mermaid
classDiagram
    direction TB
    class Application {
        +paint()
    }
    class GUIFactory {
        <<interface>>
        +createButton() Button
        +createCheckbox() Checkbox
    }
    class Button {
        <<interface>>
        +paint()
    }
    class Checkbox {
        <<interface>>
        +paint()
    }
    Application ..> GUIFactory : constructor
    GUIFactory <|.. MacOSFactory
    GUIFactory <|.. WindowsFactory
    Application --> Button
    Application --> Checkbox
```

| Factory | Button | Checkbox |
| --- | --- | --- |
| [MacOSFactory](../src/main/java/com/vural/abstractfactory/factories/MacOSFactory.java) | `MacOSButton` | `MacOSCheckbox` |
| [WindowsFactory](../src/main/java/com/vural/abstractfactory/factories/WindowsFactory.java) | `WindowsButton` | `WindowsCheckbox` |

The `Button` here exposes `paint()`. The Factory Method example has a separate
`Button` interface in its own package with a `render()` method.

## Migration notes

- `shapefactory` and `shapeabstract` are now [simplefactory](../src/main/java/com/vural/simplefactory).
  Both old demos offered the same three shapes. The second had a single
  concrete factory and no color products. The new demo keeps the original
  `Inside Circle::draw() method.` style and order. The duplicate
  `circle created` style and the `FactoryProducer.getFactory("SHAPE")`
  lookup have been retired. Use `new ShapeFactory().getShape(" circle ")`
  for text input or `create(ShapeType.CIRCLE)` for typed input.
- `factory` is now [factorymethod](../src/main/java/com/vural/factorymethod).
  The old Windows dialog used Swing and now carries that name. HTML renders
  only the markup. The synthetic click message and public `onClick()` method
  are gone. A Swing click closes the frame without terminating the process.
- `abstrac` is now [abstractfactory](../src/main/java/com/vural/abstractfactory).
  The two product messages for each family are unchanged. Callers explicitly
  choose `macos` or `windows`.
- The [original diagrams](legacy/) describe the former shape examples.

## Further reading

- [Factory Method in Java](https://refactoring.guru/design-patterns/factory-method/java/example)
- [Abstract Factory in Java](https://refactoring.guru/design-patterns/abstract-factory/java/example)
- [Java 25 Swing threading policy](https://docs.oracle.com/en/java/javase/25/docs/api/java.desktop/javax/swing/package-summary.html#threading)

## Backend example

[One payment client, two fictional banks](payments.md) pairs a request builder
and a response parser for each bank and tests both against a shared workflow.
