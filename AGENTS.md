# AGENTS.md for plexus-resources

Follow the [Plexus guide](https://github.com/codehaus-plexus/.github/blob/master/CONTRIBUTING.md). Keep one concern per PR. Show the failing and passing regression test. Discuss public API changes on the issue first. Report vulnerabilities privately.

- Resource loaders are JSR-330 components that callers look up by their `@Named` ID, so do not rename one.
- No source file refers to `plexus-xml`, but Sisu Plexus reads its `XmlStreamReader` at run time. Keep the dependency.
- The managed `plexus-utils` 4.x version keeps the 3.x one, which bundles the XML classes, off the test classpath. Keep it too.

