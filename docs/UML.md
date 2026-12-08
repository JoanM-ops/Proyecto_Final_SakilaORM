# Diagramas UML de clases (Mermaid)

## 1. Entidades (paquete com.sakila.models)

Las llaves foráneas son **agregaciones** de objetos (flechas).

```mermaid
classDiagram
direction LR
class Entity {
  <<abstract>>
  -boolean active
  -LocalDateTime lastUpdate
  +keyValues() Object[]*
  +getLabel() String*
  #fields() Map*
  +references() List
  +toMap() Map
  +getId() Object
}
class Actor {
  -Integer actorId
  -String firstName
  -String lastName
}
Entity <|-- Actor
class Address {
  -Integer addressId
  -String address
  -String address2
  -String district
  -String postalCode
  -String phone
}
Entity <|-- Address
class Category {
  -Integer categoryId
  -String name
}
Entity <|-- Category
class City {
  -Integer cityId
  -String name
}
Entity <|-- City
class Country {
  -Integer countryId
  -String name
}
Entity <|-- Country
class Customer {
  -Integer customerId
  -String firstName
  -String lastName
  -String email
  -LocalDateTime createDate
}
Entity <|-- Customer
class Film {
  -Integer filmId
  -String title
  -String description
  -Integer releaseYear
  -Integer rentalDuration
  -BigDecimal rentalRate
  -Integer length
  -BigDecimal replacementCost
  -String rating
  -String specialFeatures
}
Entity <|-- Film
class FilmActor {

}
Entity <|-- FilmActor
class FilmCategory {

}
Entity <|-- FilmCategory
class FilmText {
  -String title
  -String description
}
Entity <|-- FilmText
class Inventory {
  -Integer inventoryId
}
Entity <|-- Inventory
class Language {
  -Integer languageId
  -String name
}
Entity <|-- Language
class Payment {
  -Integer paymentId
  -BigDecimal amount
  -LocalDateTime paymentDate
}
Entity <|-- Payment
class Rental {
  -Integer rentalId
  -LocalDateTime rentalDate
  -LocalDateTime returnDate
}
Entity <|-- Rental
class Staff {
  -Integer staffId
  -String firstName
  -String lastName
  -String email
  -String username
  -String password
}
Entity <|-- Staff
class Store {
  -Integer storeId
}
Entity <|-- Store
Address --> City : city
City --> Country : country
Customer --> Store : store
Customer --> Address : address
Film --> Language : language
Film --> Language : originalLanguage
FilmActor --> Actor : actor
FilmActor --> Film : film
FilmCategory --> Film : film
FilmCategory --> Category : category
FilmText --> Film : film
Inventory --> Film : film
Inventory --> Store : store
Payment --> Customer : customer
Payment --> Staff : staff
Payment --> Rental : rental
Rental --> Inventory : inventory
Rental --> Customer : customer
Rental --> Staff : staff
Staff --> Address : address
Staff --> Store : store
Store --> Staff : manager
Store --> Address : address
```

## 2. Gestores de datos (paquete com.sakila.data)

```mermaid
classDiagram
direction TB
class iDatapost~T~ {
  <<interface>>
  +post(T) boolean
  +put(T) boolean
  +delete(T) boolean
  +get() List
  +get(Object) List
  +get(String) List
  +get(String, Object) List
  +get(LocalDate, LocalDate) List
  +find(Object) T
}
class DataContext~T~ {
  <<abstract>>
  +post(T) boolean
  +put(T) boolean
  +delete(T) boolean
  +get() List
  #map(ResultSet) T*
  #values(T) Object[]*
  #assignKey(T, long)*
}
iDatapost <|.. DataContext
DataContext ..> ConexionDB : usa
DataContext ..> SchemaInfo : metadatos
class Managers {
  +of(Class) DataContext
  +all() List
}
Managers o-- DataContext
class ActorData
DataContext <|-- ActorData
class AddressData
DataContext <|-- AddressData
class CategoryData
DataContext <|-- CategoryData
class CityData
DataContext <|-- CityData
class CountryData
DataContext <|-- CountryData
class CustomerData
DataContext <|-- CustomerData
class FilmData
DataContext <|-- FilmData
class FilmActorData
DataContext <|-- FilmActorData
class FilmCategoryData
DataContext <|-- FilmCategoryData
class FilmTextData
DataContext <|-- FilmTextData
class InventoryData
DataContext <|-- InventoryData
class LanguageData
DataContext <|-- LanguageData
class PaymentData
DataContext <|-- PaymentData
class RentalData
DataContext <|-- RentalData
class StaffData
DataContext <|-- StaffData
class StoreData
DataContext <|-- StoreData
```

## 3. MVC: controladores, vistas y reportes

```mermaid
classDiagram
direction TB
class iDataRouter~T~ {
  <<interface>>
}
class Controller~T~ {
  <<abstract>>
}
iDataRouter <|.. Controller
Controller --> DataContext : usa
Controller <|-- ActorController
Controller <|-- AddressController
Controller <|-- CategoryController
Controller <|-- CityController
Controller <|-- CountryController
Controller <|-- CustomerController
Controller <|-- FilmController
Controller <|-- FilmActorController
Controller <|-- FilmCategoryController
Controller <|-- FilmTextController
Controller <|-- InventoryController
Controller <|-- LanguageController
Controller <|-- PaymentController
Controller <|-- RentalController
Controller <|-- StaffController
Controller <|-- StoreController
class View~T~ {
  <<abstract>>
  +run()
  +capture(T)* T
  +getName()* String
}
View --> Controller : usa
class Prompt
View ..> Prompt
View <|-- ActorView
View <|-- AddressView
View <|-- CategoryView
View <|-- CityView
View <|-- CountryView
View <|-- CustomerView
View <|-- FilmView
View <|-- FilmActorView
View <|-- FilmCategoryView
View <|-- FilmTextView
View <|-- InventoryView
View <|-- LanguageView
View <|-- PaymentView
View <|-- RentalView
View <|-- StaffView
View <|-- StoreView
class MenuControl
MenuControl ..> View
MenuControl ..> ReportService
class ReportService
class Exporter
ReportService ..> Exporter
```
