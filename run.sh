#!/usr/bin/env bash
# 2026: one-command run of the Hibernate course (Linux, macOS, Git Bash on Windows). Needs JDK 11+ and Docker.
#   ./run.sh                  the same as ./run.sh course
#   ./run.sh course           every lesson in order (com.dmitry.runner.CourseRunner) with the SQL Hibernate writes
#   ./run.sh lesson14         one lesson; ./run.sh list shows them all
#   ./run.sh runner           the last main of the course (HibernateRunner, lessons 25-34)
#   ./run.sh test             JUnit tests on the database
#   ./run.sh reset            re-create the tables (empty)
#   ./run.sh stop             stop the database
# PostgreSQL 18 runs in Docker on port 5436 (DB_PORT=5440 ./run.sh uses another one). Every run starts from empty tables.
set -euo pipefail
cd "$(dirname "$0")"

PORT="${DB_PORT:-5436}"
DB_URL="jdbc:postgresql://localhost:$PORT/postgres"
JAVA="${JAVA_HOME:+$JAVA_HOME/bin/}java"
# the class path separator of the java that runs: ';' on Windows (also in Git Bash), ':' elsewhere
case "$(uname -s)" in MINGW*|MSYS*|CYGWIN*) SEP=';' ;; *) SEP=':' ;; esac
# JDK 17 on Windows would print the Cyrillic of the comments in the log as "?????" without these
JAVA_OPTS=(-Dstdout.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8)

# Git Bash would rewrite container paths into Windows paths; docker commands only
docker_cmd() { MSYS_NO_PATHCONV=1 docker "$@"; }

title() { printf '\n\033[1;36m== %s ==\033[0m\n' "$*"; }

db_up() { DB_PORT="$PORT" docker_cmd compose up -d --wait; }

reset() {
  db_up
  docker_cmd compose exec -T db psql -q -U postgres -d postgres < hibernate/db/01_schema.sql
}

# compile once and ask Maven for the class path of the dependencies; then plain java runs quickly
run_class() {
  (cd hibernate && ./mvnw -B -q compile dependency:build-classpath -Dmdep.outputFile=target/classpath.txt -Dmdep.includeScope=runtime)
  local cp
  cp="target/classes$SEP$(cat hibernate/target/classpath.txt)"
  (cd hibernate && "$JAVA" "${JAVA_OPTS[@]}" "-Dhibernate.connection.url=$DB_URL" -cp "$cp" "$@")
}

case "${1:-course}" in
  course)   reset; title "CourseRunner: every lesson, each on empty tables"; run_class com.dmitry.runner.CourseRunner ;;
  lesson*|fixes2026)
            reset; title "CourseRunner $1"; run_class com.dmitry.runner.CourseRunner "$1" ;;
  list)     run_class com.dmitry.runner.CourseRunner list ;;
  runner)   reset; title "HibernateRunner (the last main of the course)"; run_class com.dmitry.runner.HibernateRunner ;;
  test)     db_up; (cd hibernate && ./mvnw -B test "-Dhibernate.connection.url=$DB_URL") ;;
  reset)    reset; echo "Tables re-created (empty)." ;;
  stop)     docker_cmd compose down ;;
  *)
    echo "Unknown command: $1 (expected: course, lessonN, list, runner, test, reset, stop)" >&2
    exit 2
    ;;
esac
