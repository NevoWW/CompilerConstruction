class ManyArgs {
    public static void main(String[] a) {
        Xinu.printint(new Runner().run());
    }
}

class Runner {
    public int run() {
        Calc c;
        int x;
        c = new Calc();
        x = c.sum(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        Xinu.printint(x);
        x = c.sum(10, 9, 8, 7, 6, 5, 4, 3, 2, 1);
        Xinu.printint(x);
        x = c.sum(1, 2, 3, 4, 5, 6, 7, 8, 9, c.sum(1, 2, 3, 4, 5, 6, 7, 8, 9, 10));
        Xinu.printint(x);
        return 0;
    }
}

class Calc {
    public int sum(int a, int b, int c, int d, int e, int f, int g, int h, int i, int j) {
        return a + 2 * b + 3 * c + 4 * d + 5 * e + 6 * f + 7 * g + 8 * h + 9 * i + 10 * j;
    }
}