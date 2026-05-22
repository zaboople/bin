import groovy.json.JsonSlurper

/**
 * A JSON parser that makes the json easier to read. Use -help to learn more.
 */
public class MommyJson {

    static int squashLimit=3
    static boolean asAssign = false;

    public static void main(String[] args) {
        def json=null
        for (int i=0; i<args.length; i++)
            if (args[i].startsWith("-f") || args[i].startsWith("--f"))
                try {
                    json=new JsonSlurper().parse(new FileInputStream(args[++i]))
                } catch (Exception e) {
                    println("Couldn't open: "+args[i]+"\nbecause: "+e)
                    System.exit(1)
                }
            else
            if (args[i].startsWith("-s") || args[i].startsWith("--s"))
                try {
                    squashLimit=Integer.parseInt(args[++i])
                } catch (Exception e) {
                    println("Couldn't parse squash size: "+args[i]+"\nbecause: "+e)
                    System.exit(1)
                }
            else
            if (args[i].startsWith("-h") || args[i].startsWith("--h")) {
                println helpBlob
                return
            }
            else
            if (args[i].startsWith("-a") || args[i].startsWith("--a")) {
                asAssign = true;
            }
            else {
                println("Unrecognized parameter: "+args[i])
                System.exit(1)
            }

        if (json==null)
            json=new JsonSlurper().parse(System.in)
        crawl(json, asAssign ?"j" :"")
    }

    /** Does the main crawl & print. */
    private static void crawl(Object json, String mommies) {
        if (json instanceof java.util.Map) {
            if (getSize(json) <= squashLimit && !asAssign) {
                print(mommies)
                miniPrint(json)
                println()
                return
            }
            // Sorting is 1. simple values before maps/lists 2. alphabetic by key
            json=json.toSorted(
                [compare: { e1, e2 ->
                    boolean e1c=e1.value instanceof Collection || e1.value instanceof Map
                    boolean e2c=e2.value instanceof Collection || e2.value instanceof Map
                    if (e2c && !e1c)
                        -1
                    else
                    if (e1c && !e2c)
                        1
                    else
                        e1.key.compareTo(e2.key)
                }] as Comparator
            )
            if (asAssign) {
                json.each{key, value->
                    crawl(value, mommies +"."+key);
                }
            } else {
                print(mommies)
                println("{");
                json.each{key, value->
                    crawl(value, mommies +"  "+key + " :");
                }
                print(mommies)
                println("}");
            }
        } else if (json instanceof java.util.List) {
            if (getSize(json) <= squashLimit && !asAssign) {
                print(mommies)
                miniPrint(json)
                println()
                return
            }
            if (asAssign) {
                json.indexed().each{index, value->
                    //print("LIST");
                    crawl(value, mommies+"["+index+"]")
                }
            } else {
                print(mommies)
                println("[")
                final int sz=json.size()
                json.indexed().each{index, value->
                    crawl(value, mommies+"  ["+index+"] ")
                }
                print(mommies)
                println("]")
            }
        } else  {
            print(mommies)
            //print("VALUE");
            if (asAssign)
                print(" = ");
            if (asAssign && (json instanceof String)) {
                print("\"");
                print(json);
                print("\"");
            } else {
                print(json)
            }
            if (asAssign)
                println(";");
            else
                println();
        }
    }

    /** This squashes a map/list into one-line output */
    private static void miniPrint(Object json) {
        if (json instanceof Map) {
            print("{")
            int sz=json.size()
            json.eachWithIndex{key, value, index->
                print(key)
                print(": ")
                miniPrint(value)
                if (index < sz-1)
                    print(", ")
            }
            print("}")
        } else if (json instanceof List) {
            print("[")
            int sz=json.size()
            json.indexed().each{index, value->
                miniPrint(value)
                if (index<sz-1)
                    print(", ")
            }
            print("]")
        } else
            print(json)
    }

    /** This gets a size estimate on the json's nesting; we decide whether to squash or not using that value. */
    private static int getSize(Object json) {
        int mysize=1
        if (json instanceof Map)
            json.each{__, value->
                mysize+=getSize(value)
                if (mysize>squashLimit)
                    return
            }
        else if (json instanceof List)
            json.each{value->
                mysize+=getSize(value)
                if (mysize>squashLimit)
                    return
            }
        mysize
    }

    private final static String helpBlob = """
        ---------------------------------------------------------------------------------------------------

        MommyJson is a JSON pretty-printer/hand-holder for people with giant json files that are impossible
        to understand because of ridiculously deep nesting as well as massive arrays and maps. As the name
        implies, the parentage of a node is displayed to its left as a sort of breadcrumb, so that you know
        where the bleep you are.

        Note that MommyJson produces JSON-complaint output, not JSON-compliant output.

        Arguments: [-f <filename>] [-s <squash-size>] "
            -f <filename>:
                A json file we can parse. Otherwise we use stdin by default.
            -s <squash-size>:
                A numeric "depth" that tells us whether to "squash" a given node onto one line, or break
                it out into multiple lines. The larger the squash size, the more likely we will try to
                squash on one line. A value of "0" will of course disable squashing entirely. Default is 3.

        ---------------------------------------------------------------------------------------------------
    """.stripIndent()
}
