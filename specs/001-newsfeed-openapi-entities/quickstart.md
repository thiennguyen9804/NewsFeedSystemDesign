# Quickstart: NewsFeed OpenAPI Entities

## Validate the OpenAPI Specification

Once `contracts/openapi.yaml` is created, validate it with any OpenAPI 3.0.3 validator, for example:

```bash
npx @redocly/cli lint contracts/openapi.yaml
```

or with Python:

```bash
python3 -c "import yaml; yaml.safe_load(open('contracts/openapi.yaml'))"
```
