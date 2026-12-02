package com.hiltonroscoe.gufo.eventb;

import org.junit.jupiter.api.Test;
import org.semanticweb.HermiT.ReasonerFactory;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.AxiomType;
import org.semanticweb.owlapi.model.IRI;
import org.semanticweb.owlapi.model.OWLAnnotationProperty;
import org.semanticweb.owlapi.model.OWLClass;
import org.semanticweb.owlapi.model.OWLClassAssertionAxiom;
import org.semanticweb.owlapi.model.OWLEntity;
import org.semanticweb.owlapi.model.OWLNamedIndividual;
import org.semanticweb.owlapi.model.OWLOntology;
import org.semanticweb.owlapi.model.OWLOntologyIRIMapper;
import org.semanticweb.owlapi.model.OWLOntologyManager;
import org.semanticweb.owlapi.model.OWLSubClassOfAxiom;
import org.semanticweb.owlapi.profiles.OWL2DLProfile;
import org.semanticweb.owlapi.reasoner.OWLReasoner;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EventBCoverageVocabularyTest {

    private static final String NS = "https://hiltonroscoe.com/ns/gufo/eventb-coverage#";
    private static final String GUFO = "http://purl.org/nemo/gufo#";
    private static final IRI ABSTRACT_INDIVIDUAL = IRI.create(GUFO + "AbstractIndividual");
    private static final IRI ABSTRACT_INDIVIDUAL_TYPE = IRI.create(GUFO + "AbstractIndividualType");
    private static final Path SOURCE = Path.of("ontology/eventb-coverage.ttl");
    private static final String CLOSED_STATUS =
            "The closed set is context, machine, refinement, recorded, and left-in-owl.";

    @Test
    void vocabularyIsOwl2DlWithTheRegistryTerms() throws Exception {
        OWLOntology ontology = load(SOURCE);

        assertEquals(NS, ontology.getOntologyID().getOntologyIRI().orElseThrow().toString());
        assertEquals(Set.of(IRI.create(GUFO)), ontology.getDirectImportsDocuments());
        assertEquals(
                Set.of(NS + "EventBCoverage"),
                ontology.getIndividualsInSignature().stream()
                        .map(individual -> individual.getIRI().toString())
                        .collect(Collectors.toCollection(TreeSet::new)));
        assertEquals(0, ontology.getAxiomCount(AxiomType.OBJECT_PROPERTY_ASSERTION));
        assertEquals(0, ontology.getAxiomCount(AxiomType.DATA_PROPERTY_ASSERTION));
        assertEquals(1, ontology.getAxiomCount(AxiomType.SUBCLASS_OF));
        assertTrue(ontology.getObjectPropertiesInSignature().isEmpty());
        assertTrue(ontology.getDataPropertiesInSignature().isEmpty());

        var profile = new OWL2DLProfile().checkOntology(ontology).getViolations().stream()
                .map(Object::toString)
                .toList();
        assertTrue(profile.isEmpty(), String.join("\n", profile));

        OWLReasoner reasoner = new ReasonerFactory().createReasoner(ontology);
        try {
            assertTrue(reasoner.isConsistent());
            var unsatisfiable = reasoner.getUnsatisfiableClasses().getEntities().stream()
                    .filter(c -> !c.isOWLNothing())
                    .map(c -> c.getIRI().toString())
                    .toList();
            assertTrue(unsatisfiable.isEmpty(), unsatisfiable.toString());
        } finally {
            reasoner.dispose();
        }

        assertEquals(Set.of("EventBCoverage"), locals(ontology.getClassesInSignature()));
        assertEquals(Set.of(
                "clauseNumber", "status", "subject", "rodinComponent", "rodinElement",
                "refines", "guard", "action", "rationale"),
                locals(ontology.getAnnotationPropertiesInSignature()));

        var dataFactory = ontology.getOWLOntologyManager().getOWLDataFactory();
        OWLClass coverage = dataFactory.getOWLClass(IRI.create(NS + "EventBCoverage"));
        assertAbstractIndividual(ontology, coverage);

        OWLAnnotationProperty status = dataFactory.getOWLAnnotationProperty(IRI.create(NS + "status"));
        assertTrue(ontology.getAnnotationPropertyDomainAxioms(status).isEmpty());
        assertTrue(ontology.getAnnotationPropertyRangeAxioms(status).isEmpty());
        assertTrue(comment(ontology, status.getIRI()).contains(CLOSED_STATUS));
    }

    @Test
    void packagedCopyMatchesTheSourceFile() throws Exception {
        byte[] source = Files.readAllBytes(SOURCE);
        byte[] packaged;
        try (InputStream in = EventBCoverageVocabularyTest.class.getResourceAsStream(
                "/com/hiltonroscoe/gufo/eventb/eventb-coverage.ttl")) {
            assertNotNull(in);
            packaged = in.readAllBytes();
        }
        assertArrayEquals(source, packaged);

        OWLOntology ontology = load(SOURCE);
        OWLOntologyManager manager = OWLManager.createOWLOntologyManager();
        mapGufo(manager);
        OWLOntology fromClasspath = manager.loadOntologyFromOntologyDocument(
                new java.io.ByteArrayInputStream(packaged));
        assertEquals(
                ontology.getOntologyID().getOntologyIRI().orElseThrow(),
                fromClasspath.getOntologyID().getOntologyIRI().orElseThrow());
        assertEquals(ontology.getAxiomCount(), fromClasspath.getAxiomCount());
    }

    private static void assertAbstractIndividual(OWLOntology ontology, OWLClass cls) {
        assertTrue(ontology.getSubClassAxiomsForSubClass(cls).stream()
                .map(OWLSubClassOfAxiom::getSuperClass)
                .anyMatch(parent -> parent.isOWLClass()
                        && ABSTRACT_INDIVIDUAL.equals(parent.asOWLClass().getIRI())),
                cls.getIRI().toString());
        OWLNamedIndividual pun = ontology.getOWLOntologyManager().getOWLDataFactory()
                .getOWLNamedIndividual(cls.getIRI());
        var stereotypes = ontology.getClassAssertionAxioms(pun).stream()
                .map(OWLClassAssertionAxiom::getClassExpression)
                .filter(expression -> expression.isOWLClass())
                .map(expression -> expression.asOWLClass().getIRI())
                .collect(Collectors.toCollection(TreeSet::new));
        assertEquals(Set.of(ABSTRACT_INDIVIDUAL_TYPE), stereotypes, cls.getIRI().toString());
    }

    private static OWLOntology load(Path path) throws Exception {
        OWLOntologyManager manager = OWLManager.createOWLOntologyManager();
        mapGufo(manager);
        return manager.loadOntologyFromOntologyDocument(path.toFile());
    }

    /**
     * The published purl redirects through an archive that answers 503 to the
     * OWL API client. The redirect target is the gUFO document.
     */
    private static void mapGufo(OWLOntologyManager manager) {
        OWLOntologyIRIMapper mapper = iri -> {
            if (iri.toString().startsWith(GUFO)) {
                return IRI.create("https://nemo-ufes.github.io/gufo/gufo.ttl");
            }
            return null;
        };
        manager.getIRIMappers().add(mapper);
    }

    private static Set<String> locals(Set<? extends OWLEntity> entities) {
        return entities.stream()
                .map(entity -> entity.getIRI().toString())
                .filter(iri -> iri.startsWith(NS))
                .map(iri -> iri.substring(NS.length()))
                .collect(Collectors.toCollection(TreeSet::new));
    }

    private static String comment(OWLOntology ontology, IRI subject) {
        return ontology.getAnnotationAssertionAxioms(subject).stream()
                .filter(axiom -> axiom.getProperty().isComment())
                .map(axiom -> axiom.getValue().asLiteral().orElseThrow().getLiteral())
                .collect(Collectors.joining("\n"));
    }
}
