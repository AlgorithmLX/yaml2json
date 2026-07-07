# yaml2json

Little Gradle plugin, that adds converter YAML's files to JSON format.

## Usage

Implement the plugin:
```kotin
plugins {
    id("team.0mods.team") version "x.y.z" // Replace x.y.z to latest version 
}
```

And allright! Plugin will works.

If you need to configure it, use the `tasks.yaml2json` block.

Example:
```kotlin
tasks.yaml2json {
    // your options here
}
```

Properties:
| Name           | Description                                                                                                                        |
|----------------|------------------------------------------------------------------------------------------------------------------------------------|
| inputDir       | The directory from which YAML files will be retrieved and converted to JSON. Default: `src/main/resources`.                        |
| flatJsonMarker | A marker for a YAML-to-plain-JSON converter. The marker is always placed at the beginning of the file. Default: `__flatJson: true` |
| flatSelfKey    | A key that points to itself. Default: `.`                                                                                          |

Examples:

There no changes in gradle.

mytest.yml will be converted from:
```yaml
__flatJson: true
yea:
  .: YEA!
  it: It
  is:
    .: Wonderful!
    no: Or not?
```
to:
```json
{
  "yea": "YEA!",
  "yea.it": "It",
  "yea.is": "Wonderful!",
  "yea.is.no": "Or not?"
}
```
`__flatJson: true` will be ignored during convertation process.

If key is not exists, my json converts to:

```json
{
  "yea": {
    ".": "YEA!",
    "it": "It",
    "is": {
      ".": "Wonderful!",
      "no": "Or not?"
    }
  }
}
```

---

Now let's replace the default `flatJsonMarker` with our own:

```kotlin
tasks.yaml2json {
    flatJsonMarker.set($$"#$flat_json")
}
```

And be sure to change the value in our YAML file:

```diff
- __flatJson: true
+ #$flat_json
yea:
  .: YEA!
# Here your code
```
