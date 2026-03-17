
# Ticketmaster API Integration

**Package root:** `com.example.data.api.ticketmaster`  
This module wraps the [Ticketmaster Discovery API v2](https://developer.ticketmaster.com/products-and-docs/apis/discovery-api/v2/)  

It designed to support two primary use cases in VenueVoyage:
| Use Case | Short Description | Details |
|------------|------|-------------|
| UC‑01 | **Search for Event** | Query upcoming events filtered by keyword, city, or country. |
| UC‑02 | **View Event Details & Conditions** | Retrieve complete information about one specific event. |


### `TicketmasterClient.java`
A dedicated lightweight client to call the Discovery API.

 Responsibilities
- correct URLs (adds `.json` automatically if omitted).  
- Append the required `apikey` query parameter.  
- Perform a synchronous HTTP `GET` request.  
- Return the raw JSON response body (as `String`).  
- Throw `IOException` on network or API‑level errors.


#### Method 
```java
public class TicketmasterClient {
    public String get(String endpointWithParams) throws IOException
}
```

| Parameter | Type | Description |
|------------|------|-------------|
| `endpointWithParams` | `String` | Any Ticketmaster Discovery endpoint, e.g. `/events?city=Singapore` or `/events/{id}`.|
| Returns | `String` (raw JSON) |
| Throws | `IOException` when HTTP status ≥400 or body missing |

Example call (internal use within service):
```java
String json = client.get("/events?keyword=music&countryCode=SG");
```

##  Data Transfer Objects (DTOs)

These classes represent responses from the Ticketmaster Discovery v2 API.  
**They align with Ticketmaster’s JSON**. Can directly access fields or serialize to the UI‑friendly models

### A. `Event.java`

A single **event** record (concert, show etc.)

| Field | Type | Description |
|--------|------|-------------|
| `id` | `String` | Ticket’s unique event ID |
| `name` | `String` | Official event name |
| `type` | `String` | e.g., `"event"` |
| `url` | `String` | Ticketmaster web page for this event |
| `locale` | `String` | e.g., `"en-us"` |
| `dates` | `Dates` | Dates & times (see below) |
| `images` | `List<Image>` | Image metadata (URL, width, height, ratio) |
| `_embedded` | `EmbeddedVenues` | List of venues where this event happens |
| `pleaseNote` | `String` | Optional textual note from organizer |
| `priceRanges` | `PriceRange[]` | Min/max prices (currency, type) |

#### Nested Classes
- **`Dates`**  
  - `start.localDate` (e.g., `"2024-11-12"`)  
  - `start.localTime` (e.g., `"19:30:00"`)  
  - `start.dateTime` (ISO format, UTC)
- **`Image`**  
  - `url`, `width`, `height`, `ratio`
- **`EmbeddedVenues`**
  - `List<Venue> venues` (see `Venue.java`)
- **`PriceRange`**
  - `type` (e.g., `"standard"`), `currency` (`"SGD"`), `min`, `max`

#### `toString()` Output Example
```
Coldplay (2025-01-12 at National Stadium)
```

---

### B. `Venue.java`

Represents an event’s **location** information.

| Field | Type | Example |
|--------|------|----------|
| `id` | `String` | `"Z7r9jZ1AeOe6n"` |
| `name` | `String` | `"National Stadium"` |
| `city.name` | `String` | `"Singapore"` |
| `country.name` | `String` | `"Singapore"` |
| `country.countryCode` | `String` | `"SG"` |
| `address.line1` | `String` | `"1 Stadium Drive"` |
| `location.latitude` / `location.longitude` | `Double` | `1.3048`, `103.8746` |

#### `toString()` Format
```
National Stadium (Singapore, Singapore)
```
---
### C. `EventResponse.java`
Wrapper structure for a search result (`/events` endpoint) containing multiple `Event` items.

| Field | Type | Description |
|--------|------|-------------|
| `_embedded` | `EventResponse.Embedded` | Holds list of `events` |
| `page` | `EventResponse.Page` | Pagination metadata |
| `_links` | `EventResponse.Links` | API navigation links |

**`EventResponse.Page` fields:**
- `size` (number of items per page)
- `totalElements` (total events found)
- `totalPages`
- `number` (current page index)

---

## Service Layer

### `TicketmasterService.java`

This is the **main entry point** for all backend or business logic code.  
It abstracts network calls and parses results into DTOs using **Gson**.

#### Construction
```java
TicketmasterService service = new TicketmasterService();
```

This automatically initializes:
- An internal `TicketmasterClient`
- A shared `Gson` instance

---

### `searchEvents()`

```java
public List<Event> searchEvents(String keyword, String city, String countryCode)
        throws IOException
```

**Purpose:**  
Implements **UC‑01** — search upcoming events.

**Parameters**

| Name | Type | Description |
|------|------|-------------|
| `keyword` | `String` | Event name or keyword (e.g. `"Coldplay"`, `"concert"`) |
| `city` | `String` | City name filter (optional) |
| `countryCode` | `String` | ISO‑2 code, e.g. `"SG"` |

**Query Example**
```
GET https://app.ticketmaster.com/discovery/v2/events.json?
     keyword=singapore&city=Singapore&countryCode=SG
     &sort=date,asc&size=10&apikey=XXXX
```

**Behavior**
- Appends `.json` if omitted.
- Adds `apikey` parameter automatically.
- Sorts results by date ascending.
- Limits results to the first 10 events (`size=10`).

**Returns**
- A `List<Event>` (may be empty if no results).

**Example Usage**
```java
List<Event> events = service.searchEvents("music", "Singapore", "SG");
for (Event e : events) {
    System.out.println(e.name + " → " + e.url);
}
```

---

### `getEventDetails()`

```java
public Event getEventDetails(String eventId) throws IOException
```

**Purpose:**  
Implements **UC‑02** , retrieve full details for a specific event.

| Parameter | Description |
|------------|-------------|
| `eventId` | Ticketmaster event ID (`Event.id`) |

**Example Request**
```
GET https://app.ticketmaster.com/discovery/v2/events/{eventId}.json?apikey=XXXX
```

**Returns**
- Full `Event` object (including venues, images, prices).

**Use Case Example**
```java
Event detailed = service.getEventDetails("Z7r9jZ1AeOe6n");
System.out.println(detailed.toString());
```

---

---

## Demo

### `TicketmasterMain.java`

A simple console‑based example combining Ticketmaster & SerpApi queries.  
It shows how to use both `searchEvents()` and `getEventDetails()` sequentially.

**Execution Flow:**
1. Instantiate `TicketmasterService` and `SerpApiService`.
2. Call `searchEvents("singapore", null, null)` — prints events.
3. Fetch details for the first event.
4. Perform a secondary query via SerpApi (music concerts).
5. Print all results to console.

**Expected output sample**
```
Ticketmaster Concerts in Singapore ===
Taylor Swift (2025-03-07 at National Stadium)
Ed Sheeran (2025-04-12 at Marina Bay Street Circuit)
...

=== First Ticketmaster Event Details ===
Taylor Swift (2025-03-07 at National Stadium)
Venue: National Stadium (Singapore, SG)
URL: https://www.ticketmaster.sg/taylor-swift...
```

---

## Integration

### For Business Logic 
- Import and reuse the `TicketmasterService`.

### For Front End
- Example of list event:
  ```json
  {
    "name": "Concert Name",
    "dates": { "start": { "localDate": "2025-03-07" } },
    "images": [ { "url": "https://..." } ],
    "_embedded": { "venues": [ { "name": "National Stadium" } ] },
    "priceRanges": [ { "min": 120.00, "max": 250.00, "currency": "SGD" } ]
  }
  ```
- If `priceRanges` is absent, show “TBD” or “See venue for pricing”.
- Always hyperlink to `event.url` for full details.
- For front end maps:  
  Access `venue.location.latitude` and `venue.location.longitude`.

---
