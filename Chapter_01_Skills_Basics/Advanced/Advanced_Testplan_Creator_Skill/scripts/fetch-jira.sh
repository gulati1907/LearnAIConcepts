#!/usr/bin/env bash
# Fetch a JIRA issue as JSON via the JIRA Cloud REST API (v3).
# Usage: scripts/fetch-jira.sh VWO-49
# Reads JIRA_BASE_URL, JIRA_EMAIL, JIRA_TOKEN from the skill's .env (or the environment).
set -euo pipefail

KEY="${1:-}"
if [[ -z "$KEY" ]]; then
  echo "Usage: $0 <JIRA-KEY>   e.g. $0 VWO-49" >&2
  exit 1
fi

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ENV_FILE="$SCRIPT_DIR/../.env"
if [[ -f "$ENV_FILE" ]]; then
  set -a; source "$ENV_FILE"; set +a
fi

: "${JIRA_BASE_URL:?Set JIRA_BASE_URL in .env (e.g. https://yourcompany.atlassian.net)}"
: "${JIRA_EMAIL:?Set JIRA_EMAIL in .env}"
: "${JIRA_TOKEN:?Set JIRA_TOKEN in .env}"

FIELDS="summary,description,status,priority,issuetype,components,labels,fixVersions,issuelinks,attachment,assignee,reporter"

curl --silent --show-error --fail-with-body \
  --request GET \
  --url "${JIRA_BASE_URL%/}/rest/api/3/issue/${KEY}?fields=${FIELDS}" \
  --user "${JIRA_EMAIL}:${JIRA_TOKEN}" \
  --header 'Accept: application/json'
