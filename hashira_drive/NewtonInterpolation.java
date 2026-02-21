import java.io.*;
import java.math.BigInteger;
import java.util.*;
import java.util.regex.*;

public class NewtonInterpolation {

    static class Fraction {
        BigInteger num, den;

        Fraction(BigInteger n, BigInteger d) {
            if (d.signum() == 0) throw new ArithmeticException("Divide by zero");
            if (d.signum() < 0) {
                n = n.negate();
                d = d.negate();
            }
            BigInteger g = n.gcd(d);
            num = n.divide(g);
            den = d.divide(g);
        }

        static Fraction add(Fraction a, Fraction b) {
            return new Fraction(
                    a.num.multiply(b.den).add(b.num.multiply(a.den)),
                    a.den.multiply(b.den)
            );
        }

        static Fraction sub(Fraction a, Fraction b) {
            return new Fraction(
                    a.num.multiply(b.den).subtract(b.num.multiply(a.den)),
                    a.den.multiply(b.den)
            );
        }

        static Fraction mul(Fraction a, Fraction b) {
            return new Fraction(a.num.multiply(b.num), a.den.multiply(b.den));
        }

        static Fraction div(Fraction a, Fraction b) {
            return new Fraction(a.num.multiply(b.den), a.den.multiply(b.num));
        }
    }

    static class Point {
        BigInteger x, y;
        Point(BigInteger x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
    }

    public static void main(String[] args) throws Exception {

        BufferedReader br = new BufferedReader(new FileReader("test_case_file2.txt"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            sb.append(line);
        }
        br.close();

        String json = sb.toString();

        int k = extractInt(json, "\"k\"\\s*:\\s*(\\d+)");
        List<Point> points = new ArrayList<>();

        Pattern p = Pattern.compile("\"(\\d+)\"\\s*:\\s*\\{\\s*\"base\"\\s*:\\s*\"(\\d+)\"\\s*,\\s*\"value\"\\s*:\\s*\"([0-9a-zA-Z]+)\"\\s*\\}");
        Matcher m = p.matcher(json);

        while (m.find()) {
            BigInteger x = new BigInteger(m.group(1));
            int base = Integer.parseInt(m.group(2));
            BigInteger y = new BigInteger(m.group(3), base);
            points.add(new Point(x, y));
        }

        points.sort(Comparator.comparing(pnt -> pnt.x));

        Fraction[][] dd = new Fraction[k][k];
        for (int i = 0; i < k; i++) {
            dd[i][0] = new Fraction(points.get(i).y, BigInteger.ONE);
        }

        for (int j = 1; j < k; j++) {
            for (int i = 0; i < k - j; i++) {
                Fraction num = Fraction.sub(dd[i + 1][j - 1], dd[i][j - 1]);
                Fraction den = new Fraction(
                        points.get(i + j).x.subtract(points.get(i).x),
                        BigInteger.ONE
                );
                dd[i][j] = Fraction.div(num, den);
            }
        }

        Fraction result = dd[0][0];
        Fraction term = new Fraction(BigInteger.ONE, BigInteger.ONE);

        for (int i = 1; i < k; i++) {
            term = Fraction.mul(term,
                    new Fraction(points.get(i - 1).x.negate(), BigInteger.ONE));
            result = Fraction.add(result, Fraction.mul(dd[0][i], term));
        }

        System.out.println("P(0) = " + result.num + "/" + result.den);

        if (result.den.equals(BigInteger.ONE)) {
            System.out.println("Constant term = " + result.num);
        }
    }

    static int extractInt(String text, String regex) {
        Matcher m = Pattern.compile(regex).matcher(text);
        if (m.find()) return Integer.parseInt(m.group(1));
        throw new RuntimeException("Could not find k in JSON");
    }
}