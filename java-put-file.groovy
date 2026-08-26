
class JavaPutFile {
    public static void main(String[] args) {
        String packages = null, baseDir = null, className=null;
        boolean isTest = false;
        boolean isMain = false;
        String getTestFromFile = null;
        String startDirectory = ".";
        for (int i=0; i<args.length; i++) {
            String argt = args[i];
            if (!argt.startsWith("-")) {
                if (baseDir == null)
                    baseDir = argt;
                else if (packages == null)
                    packages = argt;
                else if (className == null)
                    className = argt;
                else
                    help("Don't know what to do with: $argt");
            } else if (startMatch(argt, "tes")) {
                isTest=true;
            } else if (startMatch(argt, "main")) {
                isMain=true;
            } else if (startMatch(argt, "totest") || startMatch(argt, "to-test")) {
                ++i;
                if (i==args.length)
                    help("$argt: Need name of file to copy from src/main");
                getTestFromFile = args[i];
            } else if (startMatch(argt, "help")) {
                help(null);
            } else {
                help("Don't know what to do with: $argt");
            }
        }
        if (getTestFromFile != null) {
            List twoParts = getTestFromFile.split("/src/main/java/");
            if (twoParts.size() != 2)
                help("File needs to be in src/main: $getTestFromFile");
            startDirectory = twoParts[0];
            isTest = true;
            baseDir = "";
            packages = twoParts[1]
                .replaceAll("\\.java\$", "Test") // Put "Test" on end
                .split("/").join(".");           // Turn dir path into package name
            println(packages);
        }
        if (baseDir == null)
            help("Need a base dir");
        if (packages == null)
            help("Need a base dir");

        // -----------------------------------------
        // Start with base:
        File curr = new File(new File(startDirectory), baseDir);
        checkDir(curr);
        if (isTest) {
            curr = new File(curr, "src/test/java");
            checkDir(curr);
        }
        if (isMain) {
            curr = new File(curr, "src/main/java");
            checkDir(curr);
        }
        String tempPath = curr.getCanonicalPath();
        if (tempPath.endsWith("src/main") || tempPath.endsWith("src/test")) {
            curr = mkdir(curr, "java");
        }
        tempPath = tempPath = curr.getCanonicalPath();
        if (!tempPath.contains("src/main/java") &&
            !tempPath.contains("src/test/java"))
            help("Need to know if src/main/java or src/test/java");

        System.out.println(curr.getCanonicalPath());

        // -----------------------------------------
        // Now do directories:
        List packs = packages.split("\\.");
        while (!packs.isEmpty()) {
            String next = packs.head();
            String firstChar = next.charAt(0).toString();
            boolean couldBeFile = className==null && firstChar.toUpperCase().equals(firstChar);
            packs = packs.tail();
            println("Have $curr | Next: $next | File? $couldBeFile");
            if (packs.size() == 1 && couldBeFile && packs.head().equals("java")) {
                className = next;
                packs = packs.tail();
            } else if (packs.isEmpty() && couldBeFile)
                className = next;
            else
                curr = mkdir(curr, next);
        }

        // -----------------------------------------
        // Now do file:
        if (!className) {
            help("No class name!");
        }
        if (!className.endsWith(".java"))
            className += ".java";
        curr = mkfile(curr, className);
        println("SUCCESS: " + curr.getPath());
    }

    private static void checkDir(File file) {
        if (!file.exists() && !file.isDirectory()) {
            help("Not found: $file");
        }
    }

    private static File mkdir(File file, String subdir) {
        File f = new File(file, subdir);
        if (!f.exists()) {
            println("Create ${f.getCanonicalPath()}");
            f.mkdir();
        }
        return f;
    }

    private static File mkfile(File parent, String name) {
        File f = new File(parent, name);
        if (!f.exists()) {
            println("Create ${f.getCanonicalPath()}");
            f.createNewFile();
        }
        return f;
    }


    private static boolean startMatch(String argt, String start) {
        return argt.startsWith("-${start}") || argt.startsWith("--${start}");
    }

    private static void help(String error) {
        if (error!=null)
            println("\nERROR: $error");
        println(
            """
            Usage:
                java-put-file <baseDir> [--test | --main] <package> [class]
                java-put-file -d <baseDir> -p <package> -c <class> -test -main
                java-put-file --to-test <filename>

                Class name can be put on end of package e.g. foo.bar.Dinky
                You will need --test or --main unless your baseDir includes src/main or src/test
                Use --to-test to make a src/test file from a src/main file
            """.stripIndent()
        );
        if (error!=null)
            System.exit(1);
        else
            System.exit(0);
    }
}
