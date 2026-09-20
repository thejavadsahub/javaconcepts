package oop;

//Author @dsa.java.hub
public class AccessModifiersDemo {

    public String publicField = "visible everywhere";
    protected String protectedField = "same package + subclasses";
    String defaultField = "same package only";
    private String privateField = "this class only";

    public static void main(String[] args) {
        AccessModifiersDemo demo = new AccessModifiersDemo();

        // Inside the declaring class, all four work
        System.out.println("public:    " + demo.publicField);
        System.out.println("protected: " + demo.protectedField);
        System.out.println("default:   " + demo.defaultField);
        System.out.println("private:   " + demo.privateField);

        // From ANOTHER class in package oop:
        //   demo.privateField   -> this would not compile: private is limited to the declaring class
        //   demo.defaultField   -> fine, same package
        //   demo.protectedField -> fine, same package

        // From a class in a DIFFERENT package (not a subclass):
        //   demo.defaultField   -> this would not compile: default (package-private) is limited to package oop
        //   demo.protectedField -> this would not compile: protected only opens up to subclasses, not to arbitrary outside code
        //   demo.publicField    -> fine, public is visible everywhere
    }
}
