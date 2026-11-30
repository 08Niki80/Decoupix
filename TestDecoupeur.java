import appli.model.Decoupeur;

public class TestDecoupeur {
    public static void main(String[] args) {
        Decoupeur d = new Decoupeur("C:\\iut\\test.png");

        System.out.println(d.Imagette(50, 330, 20, 300, 0x000000));
        System.out.println(d.Imagette(460, 680, 90, 320, 0x000000));
        System.out.println(d.Imagette(720, 1000, 80, 350, 0x000000));
        System.out.println(d.Imagette(80, 300, 380, 610, 0x000000));
    }
}