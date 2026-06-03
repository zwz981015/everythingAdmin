#!/bin/bash
set -e

API="http://localhost:5173/api"
FORM_NAME="E2E_form_data_test"

# Login
TOKEN=$(curl -s -X POST "$API/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | node -e "process.stdin.on('data',d=>console.log(JSON.parse(d).data.token))")
echo "Token obtained"

# Delete existing test form
FORM_ID=$(curl -s "$API/system/form/definition/page?pageNum=1&pageSize=200" \
  -H "Authorization: Bearer $TOKEN" | \
  node -e "process.stdin.on('data',d=>{const f=JSON.parse(d).data?.records?.find(r=>r.formKey==='e2e_form_data_test');console.log(f?.id||'')})")

if [ -n "$FORM_ID" ]; then
  curl -s -X DELETE "$API/system/form/definition/$FORM_ID" -H "Authorization: Bearer $TOKEN" > /dev/null
  echo "Deleted existing form $FORM_ID"
  sleep 0.5
fi

# Create form definition (ASCII-only keys to avoid URL encoding issues)
curl -s -X POST "$API/system/form/definition" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"formName\":\"$FORM_NAME\",\"formKey\":\"e2e_form_data_test\",\"status\":1,\"description\":\"E2E test form\"}" > /dev/null
echo "Form created"

sleep 1

# Get form ID
FORM_ID=$(curl -s "$API/system/form/definition/page?pageNum=1&pageSize=200" \
  -H "Authorization: Bearer $TOKEN" | \
  node -e "process.stdin.on('data',d=>{const f=JSON.parse(d).data?.records?.find(r=>r.formKey==='e2e_form_data_test');console.log(f?.id||'')})")
echo "Form ID: $FORM_ID"

if [ -z "$FORM_ID" ]; then
  echo "ERROR: Could not find created form"
  exit 1
fi

# Create fields
curl -s -X POST "$API/system/form/field" -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d "{\"formId\":$FORM_ID,\"fieldName\":\"name\",\"fieldLabel\":\"Name\",\"fieldType\":\"input\",\"sortOrder\":0,\"required\":1,\"placeholder\":\"Enter name\"}" > /dev/null
curl -s -X POST "$API/system/form/field" -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d "{\"formId\":$FORM_ID,\"fieldName\":\"age\",\"fieldLabel\":\"Age\",\"fieldType\":\"number\",\"sortOrder\":1,\"required\":0}" > /dev/null
curl -s -X POST "$API/system/form/field" -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d "{\"formId\":$FORM_ID,\"fieldName\":\"gender\",\"fieldLabel\":\"Gender\",\"fieldType\":\"select\",\"sortOrder\":2,\"required\":0,\"options\":\"Male,Female\"}" > /dev/null
curl -s -X POST "$API/system/form/field" -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d "{\"formId\":$FORM_ID,\"fieldName\":\"note\",\"fieldLabel\":\"Note\",\"fieldType\":\"textarea\",\"sortOrder\":3,\"required\":0}" > /dev/null
curl -s -X POST "$API/system/form/field" -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d "{\"formId\":$FORM_ID,\"fieldName\":\"birthday\",\"fieldLabel\":\"Birthday\",\"fieldType\":\"date\",\"sortOrder\":4,\"required\":0}" > /dev/null
curl -s -X POST "$API/system/form/field" -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d "{\"formId\":$FORM_ID,\"fieldName\":\"hobby\",\"fieldLabel\":\"Hobby\",\"fieldType\":\"checkbox\",\"sortOrder\":5,\"required\":0,\"options\":\"Reading,Sports,Music\"}" > /dev/null
echo "6 fields created"

sleep 1

# Create 5 data records using node to handle JSON properly
node -e "
async function createData() {
  for (let i = 0; i < 5; i++) {
    const data = {
      formId: $FORM_ID,
      dataJson: JSON.stringify({
        name: 'User ' + i,
        age: 20 + i * 5,
        gender: i % 2 === 0 ? 'Male' : 'Female',
        note: 'Note ' + i,
        birthday: '199' + i + '-01-01',
        hobby: i % 2 === 0 ? 'Reading' : 'Sports'
      })
    };
    await fetch('$API/system/form/data', {
      method: 'POST',
      headers: { 'Authorization': 'Bearer $TOKEN', 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    });
  }
  console.log('5 data records created');
}
createData();
"

# Verify
sleep 1
DETAIL=$(curl -s "$API/system/form/definition/$FORM_ID/detail" -H "Authorization: Bearer $TOKEN")
FIELD_COUNT=$(echo "$DETAIL" | node -e "process.stdin.on('data',d=>console.log(JSON.parse(d).data.fields.length))")
DATA_COUNT=$(curl -s "$API/system/form/data/page?formId=$FORM_ID&pageNum=1&pageSize=10" \
  -H "Authorization: Bearer $TOKEN" | node -e "process.stdin.on('data',d=>console.log(JSON.parse(d).data.total))")

echo "Verification: $FIELD_COUNT fields, $DATA_COUNT data records"
echo "Setup complete. Form: $FORM_NAME (ID: $FORM_ID)"
