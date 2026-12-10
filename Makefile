create-all-txt-java:
	find src -type f -name "*.java" -exec cat {} + > all_code.txt