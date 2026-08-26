import java.io.*;
import java.net.*;

public class StubSmtpServer {
    final static String MYEOF = ".";
    static boolean dodebug = false;

    public static void main(String[] args) throws IOException {
        if (args.length > 0) {
            String p = args[0].toLowerCase();
            if (p.startsWith("debug") || p.startsWith("-debug") || p.startsWith("--debug"))
                dodebug = true;
        }
        try (ServerSocket server = new ServerSocket(2525)) {
            debug("Stub SMTP listening on 2525");
            while (true) {
                try (Socket s = server.accept()) {
                    handle(s);
                }
            }
        }
    }

    private static void handle(Socket s) {
        var in = new BufferedReader(new InputStreamReader(s.getInputStream()));
        var out = new PrintWriter(new OutputStreamWriter(s.getOutputStream()), true);
        out.print("220 stub-smtp ready\r\n"); out.flush();
        debug("Got connection at " + new Date());
        String line;
        while ((line = in.readLine()) != null) {
            debug(line);
            String upper = line.toUpperCase();
            if (upper.startsWith("EHLO") || upper.startsWith("HELO")) {
                debug(">>> GOT EHLO/HELO");
                out.print("250-stub-smtp\r\n250 AUTH LOGIN PLAIN\r\n");
            } else if (upper.startsWith("AUTH")) {
                debug(">>> GOT AUTH");
                out.print("235 authenticated\r\n");   // accept anything
            } else if (upper.startsWith("MAIL") || upper.startsWith("RCPT")) {
                debug(">>> GOT MAIL/RCPT");
                out.print("250 ok\r\n");
            } else if (upper.startsWith("DATA")) {
                debug("MESSAGE: >>>");
                out.print("354 end with <CRLF>$MYEOF<CRLF>\r\n"); out.flush();
                String d;
                while ((d = in.readLine()) != null && !d.equals(MYEOF) && !d.startsWith("QUIT")) {
                    println(d);
                }
                if (d!=null)
                    debug(">>> LAST LINE: $d");
                out.print("250 queued\r\n");
                debug(">>> END MESSAGE");
            } else if (upper.startsWith("QUIT")) {
                debug(">>> GOT QUIT");
                out.print("221 bye\r\n"); out.flush(); break;
            } else {
                debug(">>> GOT: \"${upper}\" ");
                out.print("250 ok\r\n");
            }
            out.flush();
        }
        debug("Finished at " + new Date());
    }

    private static boolean debug(String s) {
        if (dodebug)
            println(s);
    }
}

