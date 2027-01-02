# Hotel pagination

## Try it in Postman

Send `GET http://localhost:8080/api/hotels?page=0&size=2`. Hotel browsing is public. With five hotels whose IDs are 1 through 5, the first page contains IDs 1 and 2. The next request, `?page=1&size=2`, returns 3 and 4. The last page, `?page=2&size=2`, contains only 5.

Example last-page response:

```json
{
  "content": [{"id": 5, "name": "Paradise", "city": "Pune"}],
  "page": 2,
  "size": 2,
  "totalElements": 5,
  "totalPages": 3,
  "hasNext": false
}
```

`size` is the requested maximum. Use the length of `content` for the number actually returned. A UI labelled “Page 1” should request API page 0. Enable its Next button when `hasNext` is true.

| Request | Contract |
| --- | --- |
| No paging parameters | Existing clients still receive the full JSON array. This legacy call is unbounded. Prefer paging for new clients. |
| Only `size` | Start at page 0. |
| Only `page` | Return up to 10 hotels. |
| Empty dataset or page beyond the end | 200 with empty content. An empty dataset has zero total pages. A page beyond the end retains the requested page number. |
| Negative page, size outside 1–100, noninteger input, or offset beyond the JPA integer range | 400. |

## Follow one request through the code

1. Spring MVC chooses the existing list handler when both parameters are absent. Supplying either opts into the page response.
2. The controller validates the inputs. The maximum size bounds the records materialized in one paginated request. Multiplying as a Java long catches offset overflow before the database query.
3. HotelService builds a PageRequest sorted by the primary key in ascending order. JpaRepository already supplies findAll(Pageable). Paging takes place in the database.
4. The database operation is equivalent to `SELECT ... FROM hotel ORDER BY id LIMIT 2 OFFSET 4` for page 2 of size 2. The offset counts rows, so gaps in hotel IDs are fine.
5. Spring Data returns a Page. HotelPage exposes the content and navigation fields through an application-owned DTO. This keeps JSON field names stable across internal Spring Data changes.

## Interview questions and trade-offs

**Why specify an order?** Without an explicit sort the database can return rows in different orders. Sorting by a unique primary key gives a deterministic order for a fixed dataset. If a future feature sorts by city, add ID as a tie-breaker, for example `ORDER BY city, id`. Allowlist client-selectable sort fields.

**What does an exact total cost?** A Page may need a second query to count all matching rows. Spring Data can sometimes infer the total from a short page. A Slice is useful for “Load more”: fetch up to one extra row to decide whether another slice exists without promising total pages. For filtered listings the count and data queries must use the same filters.

**Can users see duplicates across pages?** Yes. Separate HTTP requests observe the database at different times. If a row before the current offset disappears, a later request can skip a row. An insertion before the offset can repeat a row. A stable sort alone does not create a snapshot.

**When would you change the design?** Large offsets can make MySQL walk past many index entries even for a small page. Measure with representative data and EXPLAIN. For sequential browsing, keyset pagination can resume after the last returned ID: `WHERE id > ? ORDER BY id LIMIT ?`. The primary-key index supports that lookup. The trade-off is that jumping straight to an arbitrary page becomes difficult. For a compound sort, the cursor must carry both the sort value and its tie-breaker.

**What would you test?** Run `.\mvnw.cmd -Dtest=HotelPaginationTest test`. MockMvc exercises routing, argument conversion and JSON output; Mockito supplies repository results and verifies the requested page, size and sort. For database verification, request consecutive pages against the same dataset, compare their IDs, then try a partial last page, an out-of-range page and invalid input.
