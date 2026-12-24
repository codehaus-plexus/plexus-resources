# AGENTS.md for plexus-resources

The [Codehaus Plexus contributing guide](https://github.com/codehaus-plexus/.github/blob/master/CONTRIBUTING.md) covers the build, formatting, compatibility and pull requests. In short: one concern per pull request, a bug fix carries a test that fails without it, ask on the issue before changing public API, and report vulnerabilities privately. This file adds only what is easy to miss here.

- Resource loaders are JSR-330 components that callers look up by their `@Named` ID, so do not rename one.
- No source file refers to `plexus-xml`, but Sisu Plexus reads its `XmlStreamReader` at run time. Keep the dependency.
- The managed `plexus-utils` 4.x version keeps the 3.x one, which bundles the XML classes, off the test classpath. Keep it too.

