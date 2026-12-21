# atlas-meta-source

`atlas.meta-source/pack`: [atlas](https://github.com/semantic-namespace/atlas)'s
registry read by [meta-source](https://github.com/semantic-namespace/meta-source),
from a project's files, with no JVM and no code loaded.

> **Experimental.** Interfaces may change.

With the pack, meta-source reads an atlas project's EDN registry files,
the defns that name their entity with `^{:atlas.source/id …}`, and
`register!` calls written as data. It cross-references them with everything
else meta-source reads (integrant, spec, malli, Pathom, re-frame…): `where`,
`uses`, `deps`, `data`, `check`, hover and `M-.` in Emacs and VS Code, and
atlas's invariants checked as rules. What the pack adds is described in
atlas's [docs/source.md](https://github.com/semantic-namespace/atlas/blob/main/docs/source.md#what-the-atlas-pack-adds).

## Use

```sh
bbin install io.github.semantic-namespace/meta-source
```

```clojure
;; meta-source.edn, at the project root
{:registry ["registry"]
 :src ["src"]
 :packs {atlas.meta-source/pack {}}
 :deps {io.github.semantic-namespace/atlas-meta-source
        {:git/url "https://github.com/semantic-namespace/atlas-meta-source"
         :git/sha "<sha>"}}}
```

```sh
meta-source check --brief
meta-source where :fn/get-cart
```

The library brings the atlas core it is tested against (pinned in
`deps.edn`); add atlas to `:deps` yourself to read atlas's built-in
ontologies at another version.

## Develop

```sh
bb smoke                 # meta-source with the pack over atlas's cart example
clojure -M:test          # the pack's JVM tests
bb source check --root <project>   # meta-source with this pack, at the pinned commits
```

The smoke reads atlas's cart example, invariant fixtures and ontologies
from the atlas checkout `bb.edn` pins.

The pack lived in atlas's `core/src/atlas/meta_source.clj` until atlas 1dc2ce2;
this repo keeps its history.
