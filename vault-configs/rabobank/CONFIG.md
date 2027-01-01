```yaml
extensions:
  project:
    folder: Projects
  journal:
    folder: Journal
    markers-folder: Markers
    activities-section: Activities
    projects-folder: Projects
  projectjournal:
  alfred:
    contacts-path: Contacts
    projects-path: Projects
    reminders-path: Reminders
    systems-path: Systems
    teams-path: Teams
    third-parties-path: 3rd Parties
  omnifocus:
    folder: 💼 Rabobank
    exclude-prefixes:
      - ⚡️
    exclude:
      - 🤖 Routine
      - 📖 Reading material
      - 💡 Newsletter topics
      - 💶 Statements
      - 💼 Various
      - 💬 Reminders
  bilateral:
  directory:
    teams-folder: Teams
    contacts-folder: Contacts
    third-parties-folder: 3rd Parties
    contacts-section: Contacts
  markergraph:
    types:
      project:
        folder: Projects
        style-property: status
        styles:
          🟢: stroke:green
          🟠: stroke:orange
          🔴: stroke:red
          ✅: stroke:white
          🗑️: stroke:yellow
          ⛔️: stroke:gray
        default-style: stroke:purple
      contact:
        folder: Contacts
        shape: stadium
      team:
        folder: Teams
        shape: hex
```

Extensions loaded by the curator for this vault. Use the `configuration` query to see their status:

<!--query:configuration-->
<!--/query-->
