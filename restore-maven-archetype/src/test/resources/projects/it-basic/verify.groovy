import java.io.File

// The generated project is placed under project/<artifactId>/ inside the IT directory
File projectDir = new File(basedir, "project/basic-project")
assert projectDir.exists() : "Generated project directory should exist at project/basic-project"

// Check that pom.xml was generated
File pom = new File(projectDir, "pom.xml")
assert pom.exists() : "pom.xml should exist"

def content = pom.text

// Check Maven coordinates
assert content.contains("<groupId>archetype.it</groupId>") : "groupId should be 'archetype.it'"
assert content.contains("<artifactId>basic-project</artifactId>") : "artifactId should be 'basic-project'"
assert content.contains("<version>0.1-SNAPSHOT</version>") : "version should be '0.1-SNAPSHOT'"

// Check custom packaging
assert content.contains("<packaging>restore</packaging>") : "packaging should be 'restore'"

// Check that the plugin version has been interpolated (no unresolved variable)
assert !content.contains('@project.version@') : "@project.version@ should have been resolved"

// Check that the dumper plugin is configured with extensions
assert content.contains("<artifactId>dumper-maven-plugin</artifactId>") : "dumper-maven-plugin should be present"
assert content.contains("<extensions>true</extensions>") : "dumper-maven-plugin should have extensions=true"
assert content.contains("<goal>restore</goal>") : "restore goal should be configured"

// Check that the dependency plugin is configured
assert content.contains("<artifactId>maven-dependency-plugin</artifactId>") : "maven-dependency-plugin should be present"
assert content.contains("<goal>copy</goal>") : "copy goal should be configured"
assert content.contains("<id>copy-dump</id>") : "copy-dump execution should be present"

// Check default connection properties
assert content.contains("<dumper.host>localhost</dumper.host>") : "default host should be 'localhost'"
assert content.contains("<dumper.port>5432</dumper.port>") : "default port should be '5432'"
assert content.contains("<dumper.username>postgres</dumper.username>") : "default username should be 'postgres'"
assert content.contains("<dumper.database>postgres</dumper.database>") : "default database should be 'postgres'"

// Check profiles
assert content.contains("<id>localhost</id>") : "profile 'localhost' should exist"
assert content.contains("<id>remote</id>") : "profile 'remote' should exist"

return true
