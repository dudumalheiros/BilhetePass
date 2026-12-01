package school.cesar.bilhetepass.arquitetura;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "school.cesar.bilhetepass", importOptions = ImportOption.DoNotIncludeTests.class)
class ArquiteturaLimpaTest {
    @ArchTest
    static final ArchRule dominio_nao_depende_de_spring =
            noClasses().that().resideInAPackage("..dominio..")
                    .should().dependOnClassesThat().resideInAnyPackage("org.springframework..")
                    .because("o domínio tem que ser Java puro");

    @ArchTest
    static final ArchRule dominio_nao_depende_de_jpa =
            noClasses().that().resideInAPackage("..dominio..")
                    .should().dependOnClassesThat().resideInAnyPackage("jakarta.persistence..")
                    .because("a entidade de domínio é separada da @Entity");

    @ArchTest
    static final ArchRule dominio_nao_depende_da_infra =
            noClasses().that().resideInAPackage("..dominio..")
                    .should().dependOnClassesThat().resideInAnyPackage("..infra..")
                    .because("as dependências apontam para dentro");

    @ArchTest
    static final ArchRule aplicacao_nao_depende_da_infra =
            noClasses().that().resideInAPackage("..aplicacao..")
                    .should().dependOnClassesThat().resideInAnyPackage("..infra..")
                    .because("a aplicação só conhece o domínio");

    @ArchTest
    static final ArchRule aplicacao_nao_depende_de_jpa =
            noClasses().that().resideInAPackage("..aplicacao..")
                    .should().dependOnClassesThat().resideInAnyPackage("jakarta.persistence..")
                    .because("persistência é detalhe de infraestrutura");
}
