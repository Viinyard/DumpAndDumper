// Verify the dump file was created (prerequisite for restore)
File dumpFile = new File(basedir, "target/dump.sql")
assert dumpFile.isFile()      : "dump.sql should have been created in target/ by the dump goal"
assert dumpFile.length() > 0  : "dump.sql should not be empty"
// The restore goal exiting with code 0 is enforced by RestoreMojo itself (throws MojoExecutionException otherwise).
// If we reach this point the build succeeded, meaning psql restored the dump without error.
