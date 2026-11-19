## How to Test the Code

Run the following commands from the project root to build, set permissions, execute the test suites, inspect diffs, and clean temporary files:

```bash
# 1. Build the project
make clean && make

# 2. Grant execution permissions (first time only)
chmod +x tests/runtests_both.sh tests/runtests.sh tests/showdiffs.sh tests/showdiffs_personal.sh tests/cleantests.sh

# 3. Run the public and personal test suites
bash tests/runtests_both.sh && bash tests/runtests.sh

# 4. Inspect failures (diffs)
bash tests/showdiffs.sh           # Public tests
bash tests/showdiffs_personal.sh  # Personal tests

# 5. Clean temporary test files (optional)
bash tests/cleantests.sh