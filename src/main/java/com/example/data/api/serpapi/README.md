# SerpApi Integration — Developer Documentation

**Package Root:** `com.example.data.api.serpapi ` 

Is used alongside Ticketmaster data to **UC‑01 (Search for Event)** and **UC‑02 (View Event Details)**.

---

##  HTTP Client Layer

### `SerpApiClient.java`

Handles HTTPS connections to SerpApi using **OkHttp**.

#### Responsibilities

- Build valid queries for SerpApi’s `google_events` engine.  
- Add query parameters (`engine`, `gl`, `hl`, `api_key`).  
- Perform synchronous HTTP GET requests.  
- Return the raw JSON response.  
- Throw `IOException` when an error occurs.

#### Method Summary

```java
public class SerpApiClient {

    private final OkHttpClient httpClient = new OkHttpClient();

    /**
     * Executes a Google Events search on SerpApi.
     * @param query Search text, already URL‑encoded by caller
     * @return Raw JSON string from SerpApi
     * @throws IOException if HTTP request fails or response invalid
     */
    public String searchEvents(String query) throws IOException { ... }
}
```

| Parameter | Type | Description |
|------------|-----|-------------|
| `query` | `String` | Fully URLencoded search text (for example: `"Coldplay+concerts+in+Singapore"`) |

**Constructed URL:**

```
https://serpapi.com/search.json
    ?engine=google_events
    &q=<query>
    &gl=sg
    &hl=en
    &api_key=<API_KEY>
```

**Example:**
```java
String json = client.searchEvents("musicconcerts+in+Singapore");
```

---


## Data Transfer Objects (DTOs)

### `SerpApiEvent.java`

Represents a **single event** item from the SerpApi `events_results` array.

| Field | Type | Description |
|--------|------|-------------|
| `title` | `String` | Event or concert name. |
| `date` | `DateInfo` | Object containing date information. |
| `address` `List<String>` | Address lines for the event venue. |
| `link` | `String` | External link to the event or ticket page. |
| `venue` | `Venue` | Venue name or identifier. |
| `thumbnail_list` | `List<Image>` | Thumbnail image URLs. |
| `description` | `String` | Event description or summary. |
| `ticket_info` | `List<TicketInfo>` | Ticket sources or purchase links. |

#### Nested Classes

| Class | Fields | Description |
|--------|---------|-------------|
| `Venue` | `name` | Name of the venue. |
| `Image` | `thumbnail` | URL for the event’s image thumbnail. |
| `DateInfo` | `start_date`, `when` | Machine and human‑friendly date data. |
| `TicketInfo` | `source`, `link`, `link_type` | Ticket link metadata. |

#### `toString()` Example Output
```
Coldplay: Music of the Spheres World Tour
├─ Date: Fri, Mar 14 · 7:00 PM
├─ Address: National Stadium,allang, Singapore
├─ Venue: National Stadium
├─ Link: https://www.google.com/events?id=XYZ
└─ Description: Coldplay returns to Singapore for two nights only.
```

---

### `SerpApiResponse.java`

Represents the **root‑level object returned by the SerpApi Google Events API.

| Field | Type | Description |
|--------|------|-------------|
| `events_results` | `List<SerpApiEvent>` | Main list of event data. |
| `search_metadata` | `SearchMetadata` | Metadata about the request. |
| `search_parameters` | `SearchParameters` | Parameters SerpApi received. |

#### Nested Classes

| Class | Field(s) | Description |
|--------|-----------|-------------|
| `SearchMetadata` | `id`, `status`, `json_endpoint` | Metadata about execution and response. |
| `SearchParameters` | `engine`, `q`, `gl`, `hl` | Repeats the parameters submitted with the search request. |

---


## Service Layer

### `SerpApiService.java`

Abstracts the core logic of querying, fetching, and parsing SerpApi results into Java objects.

#### Fields
| Field | Type | Description |
|--------|------|-------------|
| `client` | `SerpApiClient` | Performs the raw HTTP requests. |
| `gson` | `Gson` | Parses JSON into Java DTOs. |

---

###  `searchSingaporeConcerts()`

```java
public List<SerpApiEvent> searchSingaporeConcerts(String keyword)
        throws IOException
```

**Purpose:**  
Implements **UC‑01 — Search for Event** using SerpApi. It builds a query string and retrieves events related to concerts or a specific artist in **Singapore**.

**Parameters:**

| Parameter | Type | Description |
|------------|------|-------------|
| `keyword` | `String` | Generic event keyword such as `"concerts"` or an artist name like `"Taylor Swift"`. |

**Behavior:**
1. Builds the query string:  
   ```
   <keyword> concerts in Singapore
   ```
2. URL‑encodes the query with UTF‑8.
3. Sends it to `SerpApiClient.searchEvents()`.
4. Parses the returned JSON into `SerpApiResponse`.
5. Returns a list of `SerpApiEvent` objects or an empty list if none found.

**Example Usage:**

```java
SerpApiService serpApi = new SerpApiService();
List<SerpApiEvent> events = serpApi.searchConcerts("music");
for (SerpApiEvent e : events) {
    System.out.println(e.title + " — " + e.venue.name);
}
```

**Returns:**  
List of `SerpApiEvent` objects.  
**Throws:**  
`IOException` for connection or parsing errors.

---

### Example Execution

Used within `TicketmasterMain.java` for demonstration and testing.

```java
System.out.println("\n=== SerpApi Concerts in Singapore ===List<SerpApiEvent> serpEvents =
        serpApiService.searchSingaporeConcerts("music");
serpEvents.stream().limit(10).forEach(System.out::println);
```

**Console Output Example:**
```
=== SerpApi Concerts in Singapore ===
The Weeknd: After Hours Til Dawn Tour
├─ Date: Sat, Apr 12 · 8:00 PM
├─ Address: National Stadium, 1 Stadium Dr, Singapore
├─ Venue: National Stadium
├─ Link: https://serpapi/event/the-weeknd
└─ Description: The Weeknd live in Singapore for two nights```
```
---

## Integration Guidelines

### For / Business Logic Developers
- Use `SerpApiService.searchSingaporeConcerts(keyword)` to get a list of public events.
- Combine these with results from Ticketmaster for richer event coverage.
- Caching is recommended to reduce API calls latency.
- Store only essential event fields if persisting results.

### For Front‑End Developers
Expect data in JSON‑like structure such as:

```json
{
  "title": "Taylor Swift: The Eras Tour",
  "date": {
    "start_date": "2025-03-07",
    "when": "Fri, Mar 07 · 6:00 PM"
  },
  "address ["1 Stadium Dr", "Singapore 397629"],
  "venue": { "name": "National Stadium" },
  "link": "https://www.google.com/event?id=eras-tour",
  "description": "Taylor Swift performing live in Singapore.",
  "thumbnail_list": [
    { "thumbnail": "https://serpapi.com/image?id=abc" }
  ],
  "ticket_info": [
    {
      "source": "Ticketmaster",
      "link": "https://ticketmaster.sg/event/eras-tour",
      "link_type": "tickets"
    }
  ]
}
```

Front‑end guidance:
- Display `title`, `date.when`, and `venue.name` prominently.
- Use the first image from `thumbnail_list` for display cards.
- Link event to either `ticket_info[0].link` `link`.

---

## Combined Use with Ticketmaster

| Aspect | Ticketmaster | Serp |
|--------|---------------|---------|
| Source | Official Ticketmaster database | Google‑indexed listings |
| Event coverage | High‑fidelity, official events | Wider coverage,‑indexed |
| Filtering | Keyword, city country parameters | Free‑form search queries |
 Recommended usage | Primary authoritative data | Supplementary |

Use both APIs together through an **aggregator service for best reliability and completeness.

---
