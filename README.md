# Hyper checkbox array repro

Minimal Hyper repro for a server-backed checkbox-array signal that does not update on first load.

## Run

```bash
clojure -M -m hyper-checkbox-array.core
```

Open:

- `http://localhost:4000/`

## Repro

1. Open the page.
2. Confirm the page shows 3 checkboxes and a signal dump from `<pre data-json-signals></pre>`.
3. Confirm the initial signal dump shows `ids: []`.
4. Click checkbox `a`.
5. Expected: the signal dump updates to include `a`.
6. Actual: the signal dump stays unchanged on first load.

## Suspected cause

The likely issue is that Datastar's checkbox-array binding wants to materialize
the signal into an array with one slot per checkbox, using blank strings for
unchecked entries. In a plain Datastar-only page that shape is created on the
client and the array starts working.

In this Hyper repro, the signal is server-backed and starts as `[]`. On initial
connect, Hyper sends an early `datastar-patch-signals` event with:

```json
{"ids":[]}
```

That appears to clobber Datastar's client-side checkbox-array materialization,
so the checkboxes can toggle visually without updating the shared signal.

## Workaround

One workaround is to initialize the signal as an array of blank strings instead
of `[]`, for example:

```clojure
(h/signal :ids ["" "" ""])
```

More generally, the signal can be initialized to as many blank-string slots as
the checkbox group needs. With that shape already present, the checkbox-array
binding updates correctly.

## Notes

- This uses Hyper defaults, including Hyper's default Datastar script.
- The same checkbox-array pattern works in a plain Datastar-only HTML page, so this repro is meant to isolate the Hyper interaction.
- If you inspect the SSE stream in the browser Network tab, Hyper sends an early `datastar-patch-signals` event with `{"ids":[]}`.
