File dumpFile = new File(basedir, "target/dump.sql")

assert dumpFile.isFile() : "dump.sql should have been created in target/"
assert dumpFile.length() > 0 : "dump.sql should not be empty"
