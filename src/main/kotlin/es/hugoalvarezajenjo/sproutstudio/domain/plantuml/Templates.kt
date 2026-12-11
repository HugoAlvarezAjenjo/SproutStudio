package es.hugoalvarezajenjo.sproutstudio.domain.plantuml

/**
 * A ready-made diagram or block the user can insert. [body] is the full text in snippet syntax
 * ([Snippet]): holes to Tab through, and where the caret ends. [whole] templates are complete
 * diagrams (shown in the gallery and offered on an empty file); the rest are blocks you drop into
 * an existing diagram.
 */
data class Template(
    val id: String,
    val name: String,
    val category: String,
    val body: String,
    val whole: Boolean = true,
) {
    /** Body without its snippet markers ([Snippet]), for rendering a preview. */
    val previewSource: String get() = Snippet.parse(body).text
}

/** The built-in template catalogue, grouped by category for the gallery. */
object Templates {
    val all: List<Template> = listOf(
        // ── whole diagrams ──
        Template("seq", "Sequence", "UML",
            "@startuml\nactor User\nparticipant App\ndatabase DB\n\nUser -> App: $0request\nApp -> DB: query\nDB --> App: rows\nApp --> User: response\n@enduml\n"),
        Template("class", "Class", "UML",
            "@startuml\nclass $0Animal {\n  +name: String\n  +speak()\n}\nclass Dog\nclass Cat\nAnimal <|-- Dog\nAnimal <|-- Cat\n@enduml\n"),
        Template("activity", "Activity", "UML",
            "@startuml\nstart\n:$0Do something;\nif (Is it done?) then (yes)\n  :Celebrate;\nelse (no)\n  :Try again;\nendif\nstop\n@enduml\n"),
        Template("state", "State", "UML",
            "@startuml\n[*] --> $0Idle\nIdle --> Working : start\nWorking --> Idle : done\nWorking --> [*]\n@enduml\n"),
        Template("usecase", "Use case", "UML",
            "@startuml\nleft to right direction\nactor $0User\nrectangle System {\n  User --> (Log in)\n  User --> (Sign up)\n}\n@enduml\n"),
        Template("component", "Component", "UML",
            "@startuml\ncomponent [$0Frontend]\ncomponent [Backend]\ndatabase DB\n[Frontend] --> [Backend]\n[Backend] --> DB\n@enduml\n"),
        Template("object", "Object", "UML",
            "@startuml\nobject $0user\nuser : name = \"Ada\"\nuser : id = 42\n@enduml\n"),
        Template("deployment", "Deployment", "UML",
            "@startuml\nnode $0Server {\n  artifact app.jar\n}\ncloud Internet\nInternet --> Server\n@enduml\n"),
        Template("er", "Entity-relationship", "UML",
            "@startuml\nentity $0User {\n  * id : int\n  --\n  name : text\n}\nentity Order {\n  * id : int\n  --\n  user_id : int\n}\nUser ||--o{ Order\n@enduml\n"),
        // ── C4 and cloud: PlantUML's bundled stdlib, so these work offline ──
        Template("c4-context", "C4 Context", "C4",
            "@startuml\n!include <C4/C4_Context>\ntitle System context\n\nPerson(customer, \"\${1:Customer}\", \"\${2:Orders pizza online}\")\nSystem(shop, \"\${3:Pizza Shop}\", \"\${4:Takes and tracks orders}\")\nSystem_Ext(pay, \"Payment Provider\")\n\nRel(customer, shop, \"Orders from\")\nRel(shop, pay, \"Charges the card via\")\nSHOW_LEGEND()\n@enduml\n"),
        Template("c4-container", "C4 Container", "C4",
            "@startuml\n!include <C4/C4_Container>\ntitle Containers\nLAYOUT_LEFT_RIGHT()\n\nPerson(customer, \"Customer\")\nSystem_Boundary(shop, \"Pizza Shop\") {\n  Container(web, \"$0Web App\", \"Kotlin\", \"Order screens\")\n  Container(api, \"API\", \"Ktor\", \"Order logic\")\n  ContainerDb(db, \"Orders DB\", \"PostgreSQL\")\n}\n\nRel(customer, web, \"Uses\", \"HTTPS\")\nRel(web, api, \"Calls\", \"JSON\")\nRel(api, db, \"Reads and writes\", \"SQL\")\nSHOW_LEGEND()\n@enduml\n"),
        Template("aws", "AWS architecture", "Cloud",
            "@startuml\n!include <awslib14/AWSCommon>\n!include <awslib14/General/Users>\n!include <awslib14/ApplicationIntegration/APIGateway>\n!include <awslib14/Compute/Lambda>\n!include <awslib14/Database/DynamoDB>\nleft to right direction\n\nUsers(users, \"$0Customers\", \"web and mobile\")\nAPIGateway(api, \"Orders API\", \"REST\")\nLambda(fn, \"Place order\", \"Kotlin\")\nDynamoDB(table, \"Orders\", \"table\")\n\nusers --> api\napi --> fn\nfn --> table\n@enduml\n"),
        Template("azure", "Azure architecture", "Cloud",
            "@startuml\n!include <azure/AzureCommon>\n!include <azure/Web/AzureWebApp>\n!include <azure/Compute/AzureFunction>\n!include <azure/Databases/AzureCosmosDb>\nleft to right direction\n\nAzureWebApp(web, \"$0Web front\", \"App Service\")\nAzureFunction(fn, \"Order worker\", \"Functions\")\nAzureCosmosDb(db, \"Orders\", \"NoSQL\")\n\nweb --> fn\nfn --> db\n@enduml\n"),
        // ── non-UML ──
        Template("mindmap", "Mind map", "Other",
            "@startmindmap\n* \${1:Idea}\n** \${2:Branch one}\n*** \${3:Detail}\n** \${4:Branch two}\n@endmindmap\n"),
        Template("wbs", "Work breakdown", "Other",
            "@startwbs\n* \${1:Project}\n** \${2:Phase 1}\n*** \${3:Task A}\n*** \${4:Task B}\n** \${5:Phase 2}\n@endwbs\n"),
        Template("gantt", "Gantt", "Other",
            "@startgantt\nProject starts 2024-01-01\n[$0Design] lasts 5 days\n[Build] lasts 10 days\n[Build] starts at [Design]'s end\n@endgantt\n"),
        Template("json", "JSON", "Other",
            "@startjson\n{\n  \"\${1:name}\": \"\${2:Ada}\",\n  \"roles\": [\"admin\", \"user\"]\n}\n@endjson\n"),
        Template("salt", "Wireframe (salt)", "Other",
            "@startsalt\n{+\n  Login | \"$0        \"\n  Password | \"****    \"\n  [Cancel] | [  OK  ]\n}\n@endsalt\n"),
        // ── blocks to drop into an existing diagram ──
        Template("block-note", "Note", "Blocks",
            "note \${1:right}\n  \${2:Your note here}\nend note\n$0", whole = false),
        Template("block-alt", "Alt / else", "Blocks",
            "alt \${1:success}\n  A -> B: \${2:ok}\nelse \${3:failure}\n  A -> B: \${4:error}\nend\n$0", whole = false),
        Template("block-loop", "Loop", "Blocks",
            "loop \${1:every item}\n  A -> B: \${2:step}\nend\n$0", whole = false),
        Template("block-group", "Group / box", "Blocks",
            "box \"\${1:Service}\"\n  participant \${2:A}\n  participant \${3:B}\nend box\n$0", whole = false),
        Template("block-ref", "Ref", "Blocks",
            "ref over \${1:A, B} : \${2:see other diagram}\n$0", whole = false),
    )

    val wholeDiagrams: List<Template> get() = all.filter { it.whole }

    /** Category order for the gallery; anything else goes last. */
    private val order = listOf("UML", "C4", "Cloud", "Other", "Blocks")
    val byCategory: List<Pair<String, List<Template>>>
        get() = all.groupBy { it.category }.toList().sortedBy { order.indexOf(it.first).let { i -> if (i < 0) order.size else i } }
}
