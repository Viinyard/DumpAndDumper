import java.io.File

// The generated project is placed under project/<artifactId>/ inside the IT directory
File projectDir = new File(basedir, "project/my-dump")
assert projectDir.exists() : "Generated project directory should exist at project/my-dump"

// Check that pom.xml was generated
File pom = new File(projectDir, "pom.xml")
assert pom.exists() : "pom.xml should exist"

def content = pom.text

// Check Maven coordinates
assert content.contains("<groupId>com.example</groupId>") : "groupId should be 'com.example'"
assert content.contains("<artifactId>my-dump</artifactId>") : "artifactId should be 'my-dump'"
assert content.contains("<version>1.0.0</version>") : "version should be '1.0.0'"

// Check custom packaging
assert content.contains("<packaging>dump</packaging>") : "packaging should be 'dump'"

// Check that the plugin version has been interpolated (no unresolved variable)
assert !content.contains('${project.version}') : "\${project.version} should have been resolved"

// Check that the dumper plugin is configured
assert content.contains("<artifactId>dumper-maven-plugin</artifactId>") : "dumper-maven-plugin should be present"

// Check profiles
assert content.contains("<id>localhost</id>") : "profile 'localhost' should exist"
assert content.contains("<id>remote</id>") : "profile 'remote' should exist"

return true

