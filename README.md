# Event-B coverage vocabulary

Shared vocabulary for a registry of specification sentences formalized as Rodin components. Version 0.1.0-SNAPSHOT.

Ontology IRI: `https://hiltonroscoe.com/ns/gufo/eventb-coverage#`

Prefix: `ebcov`

Source file: `ontology/eventb-coverage.ttl`. The jar copies that file to `com/hiltonroscoe/gufo/eventb/eventb-coverage.ttl`. Artifact `com.hiltonroscoe.gufo:gufo-eventb-coverage`.

The file declares one class and its annotation properties. It contains no registry individuals. `EventBCoverage` is a `gufo:AbstractIndividualType` and a subclass of `gufo:AbstractIndividual`. The file imports gUFO for that classification. It specializes no published document, legal, bibliographic, or requirements class.

## Terms

| Local name | Kind |
|---|---|
| `EventBCoverage` | class, abstract individual |
| `clauseNumber` | annotation property |
| `status` | annotation property |
| `subject` | annotation property |
| `rodinComponent` | annotation property |
| `rodinElement` | annotation property |
| `refines` | annotation property |
| `guard` | annotation property |
| `action` | annotation property |
| `rationale` | annotation property |

`status` is a plain string. The closed set is `context`, `machine`, `refinement`, `recorded`, and `left-in-owl`.

- `context` is a shallow carrier set or axiom. `rodinComponent` and `rodinElement` are required.
- `machine` is an abstract-machine variable, invariant, or event. Both are required.
- `refinement` is a concrete event or a gluing invariant. Both are required.
- `recorded` is behavioral, and not in this development. `rationale` is required.
- `left-in-owl` is state-independent. The OWL module keeps it. `rationale` is required.

`subject` names the OWL class the row formalizes or deliberately leaves in OWL. It is absent when the Rodin element is machine state with no gUFO class. `guard` and `action` repeat, in the same spelling as the Rodin predicate or assignment. A generator copies them. It does not infer them from OWL.

Registry individuals stay in the specification repository. Their local names use that specification's prefix.

## Use from a specification ontology

A reasoned module does not `owl:imports` this ontology. A registry under `eventb/` does. The registry does not import the reasoned module. Do not copy this file into the specification repository.

## Build

Java 25. OWL API 5.1.20 and HermiT 1.4.5.519 are test dependencies. The jar has no runtime dependency.

```powershell
.\mvnw.cmd test
```

## CI

GitHub Actions runs the same gate on every pull request and push to `main` (`gate / gate` is the required check). Local: `.\mvnw.cmd test` — identical to what CI runs.
