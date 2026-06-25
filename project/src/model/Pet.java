package model;

// Pet model - data stored in PostgreSQL via PetDAO
public class Pet {
    public int id, age;
    public String name, species, breed, owner, phone;
    public double weight;

    public Pet(int id, String name, String species, String breed,
               int age, double weight, String owner, String phone) {
        this.id = id; this.name = name; this.species = species;
        this.breed = breed; this.age = age; this.weight = weight;
        this.owner = owner; this.phone = phone;
    }

    public void show() {
        System.out.println("  ID      : " + id);
        System.out.println("  Name    : " + name);
        System.out.println("  Species : " + species);
        System.out.println("  Breed   : " + breed);
        System.out.println("  Age     : " + age + " months");
        System.out.println("  Weight  : " + weight + " kg");
        System.out.println("  Owner   : " + owner);
        System.out.println("  Phone   : " + phone);
        System.out.println("  ----------------------------");
    }
}
