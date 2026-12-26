# nitro-ui-modules

Native modules for [NitroUI](https://nitro-ui.com), by [Jellify](https://github.com/Jellify-Music). Each folder in `packages/` is one npm package.

| Package | What it does |
| --- | --- |
| [`nitro-ui-sleep-timer`](packages/nitro-ui-sleep-timer) | Runs Swift, Kotlin or JavaScript code once, after a duration or at a set time, without polling |

## Develop

You need [Bun](https://bun.sh) and the [NitroUI toolchain](https://nitro-ui.com/docs/installation).

```sh
bun install
bun example ios
bun example android
```

The example app is in `apps/nitro-ui-example`. It plays music with `nitro-ui-player` and pauses it natively. `patches/` gives that player a public Swift `pause()`, which version 0.2.0 doesn't have. After you change a `.nitro.ts` spec, run `bun install` to regenerate the bindings, then update the Swift and Kotlin code.
