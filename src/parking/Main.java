package parking;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
//parking lot - has one instance and paymentStrategy
// It has Vehicle entry at parkingFloors having parking spot

//We have Tickets generated with parkingSot, vehicle entry and exit

//PakingLot - can parkVehicle , get ticket, checkOut by paying using ticket and some payment NoSuchMethodError
enum VehicleType {MOTORCYCLE, CAR, TRUCK};
enum SpotType {MOTORCYCLE, COMPACT, LARGE};

//Vehicle an abstract class that takes Liscene and Type as final

abstract class Vehicle{
    private final String liscense;
    private final VehicleType type;
    protected Vehicle(String liscense, VehicleType type){
        this.liscense = liscense;
        this.type = type;
    }
    //getter
    public String getLiscence(){return liscense;}
    public VehicleType getType(){ return type;}

}
//implementations
class Motorcycle extends Vehicle {
    public Motorcycle(String liscense){
        super(liscense, VehicleType.MOTORCYCLE);
    }
}
class Car extends Vehicle {
    public Car(String liscense){
        super(liscense, VehicleType.CAR);
    }
}
class Truck extends Vehicle {
    public Truck(String liscense){
        super(liscense, VehicleType.TRUCK);
    }
}
//Spot - may have a Vehicle and its Type
class Spot{
    private final String id;
    private final SpotType type;
    private Vehicle curVehicle;
    private boolean isFree = true;

    //Create a spot with type and id
    public Spot(String id, SpotType type){
        this.id = id;
        this.type = type;
    }

    public String getId() { return id; }
    public SpotType getType() { return type; }
    public Vehicle getCurrentVehicle() { return curVehicle; }

    public synchronized boolean isAvailable() {return isFree;}
    public synchronized boolean reserve(Vehicle vehicle){
        if(!isFree) return false;
        this.curVehicle = vehicle;
        this.isFree = false;
        return true;
    }
    public synchronized void release(){
        this.curVehicle = null;
        this.isFree = true;
    }
}
// Above spot will live on parkingFloors
//Floor - name and spots
class ParkingFloor {
    private final String name;
    private final List<Spot> spots = new CopyOnWriteArrayList<>();

    //const - just name
    public ParkingFloor(String name){
        this.name = name;
    }
    public void addSpot(Spot spot){
        this.spots.add(spot);
    }
    public List<Spot> getSpots(){return spots;}
    public String getName(){ return name;}
}

// I i will create Ticket for Spot and Vehicle which logs, entry and exit
// calculate fees based on duration (using pricingStrategy) and set it back in Ticket

class Ticket {
    private static final AtomicInteger counter = new AtomicInteger(1);
    //set in const if final
    private final String ticketId;
    private final Vehicle vehicle; //one ticket for one vehicle
    private final Spot spot;
    private final long entryTime;
    private long exitTime; //can't set intially so not final
    private double fee;
    private boolean isPaid;

    public Ticket(Vehicle vehicle, Spot spot){
        this.ticketId = "TKT-"+counter.getAndIncrement();
        this.vehicle = vehicle;
        this.spot = spot;
        this.entryTime = System.currentTimeMillis();
    }
    //getter
    public String getTicketId() { return ticketId; }
    public Vehicle getVehicle() { return vehicle; }
    public Spot getSpot() { return spot; }
    public long getEntryTime() { return entryTime; }
    public long getExitTime() { return exitTime; }
    //setter
    public void setExitTime(long exitTime) { this.exitTime = exitTime; }
    public double getFee() { return fee; }
    public void setFee(double fee) { this.fee = fee; }
    public boolean isPaid() { return isPaid; }
    public void pay() {
        this.isPaid = true;
        this.spot.release();
    }
}
// pricing Strategy how you calculate prices using duration
interface PricingStrategy {
    double calculateFee(long durationMs);
}

class HourlyPricing implements PricingStrategy {
    private final double hourlyRate;
    public HourlyPricing(double rate) { this.hourlyRate = rate; }

    @Override
    public double calculateFee(long durationMs) {
        double hours = Math.ceil(durationMs / 3600000.0);
        return Math.max(1.0, hours) * hourlyRate;
    }
}
//going to pay using what??
enum PaymentType {CASH, UPI};
// have TransactionId and amount

abstract class Payment{
    private final String transactionId;
    protected double amount;

    protected Payment(double amount){
        this.transactionId = "TXN-"+UUID.randomUUID().toString().substring(0,8).toUpperCase();
        this.amount = amount;
    }
    //forcing subclasses to override
    public abstract boolean process();
    public String getTransactionId() {
        return transactionId;
    }
}
class CashPayment extends Payment{
    public CashPayment(double amount){ super(amount);}
    @Override
    public boolean process(){
        System.out.println("Cash processed of " + amount +" via Transaction: " + getTransactionId());
        return true;
    }
}
class UpiPayment extends Payment{
    public UpiPayment(double amount){ super(amount);}
    @Override
    public boolean process(){
        System.out.println("UPI processed of " + amount +" via Transaction: " + getTransactionId());
        return true;
    }
}

//Factory Pattern to get give us Payment by PaymentType
// we are passing PaymentType and amount to create Object of Payment type
class PaymentFactory {
    public static Payment createPayment(PaymentType type, double amount){
        switch(type){
            case CASH: return new CashPayment(amount);
            case UPI: return new UpiPayment(amount);
            default: throw new IllegalArgumentException("Unknown payment type:"+ type);
        }
    }
}

// Now we create parkingLot which we need to interact
// Has singleton instance
// has floors, map of tickets - , pricingStrategy

//provides fun - addFloor, setPricingStrategy, parkVehicle (find spots && check compatibility && generate ticket)
//checkout (use ticketId and Payment Type - mark exit Time, calc Fee, createPayment,  )

class ParkingLot {
    private static volatile ParkingLot instance;
    private final String name;
    private final List<ParkingFloor> floors = new CopyOnWriteArrayList<>();
    private final ConcurrentHashMap<String, Ticket> activeTickets = new ConcurrentHashMap<>();
    private PricingStrategy pricingStrategy = new HourlyPricing(5.0); //hourlyRate

    private ParkingLot(String name){
        this.name = name;
    }
    public static ParkingLot getInstance(String name){
        if(instance == null){
            synchronized(ParkingLot.class){
                if(instance == null){
                    instance = new ParkingLot(name);
                }
            }
        }
        return instance;
    }
    public void addFloor(ParkingFloor floor) {floors.add(floor); }
    public void setPricingStrategy(PricingStrategy strategy) {this.pricingStrategy = strategy;}

    private boolean isSpotCompatible(VehicleType vehicleType, SpotType spotType){
        switch(vehicleType){
            case MOTORCYCLE: return spotType == SpotType.MOTORCYCLE || spotType == SpotType.COMPACT || spotType == SpotType.LARGE;
            case CAR: return spotType == SpotType.COMPACT || spotType == SpotType.LARGE;
            case TRUCK: return  spotType == SpotType.LARGE;
            default: return false;
        }
    }

    //park Vehicle - by using parkingFloor and checking spot avl, and generate Ticket
    // find spots from floor and create ticket with that spot and Vehicle
    public synchronized Ticket parkVehicle(Vehicle vehicle){
        for(ParkingFloor floor: floors){
            for(Spot spot: floor.getSpots()){
                if(spot.isAvailable() && isSpotCompatible(vehicle.getType(), spot.getType())){
                    if(spot.reserve(vehicle)){
                        Ticket ticket = new Ticket(vehicle, spot);
                        activeTickets.put(ticket.getTicketId(), ticket);
                        return ticket;
                    }
                }
            }
        }
        // throw new RuntimeException("Parking Full");
        return null;
    }
    //Checkout Vehicle by using ticketId & using PaymentType
    public synchronized boolean checkoutVehicle(String ticketId, PaymentType paymentType){
        Ticket ticket = activeTickets.get(ticketId);
        if(ticket == null){
            System.out.println("CheckoutErr: TicketId: "+ticketId+"not found");
            return false;
        }
        //mark exit time now, cal duration, cal fee using pricingStrategy, setfee in Ticket,
        //Pay using Payment, use Ticket.pay to release spot and remove this ticket from activeTickets
        ticket.setExitTime(System.currentTimeMillis() + 7200000);
        long duration = ticket.getExitTime() - ticket.getEntryTime();
        double fee = pricingStrategy.calculateFee(duration);
        ticket.setFee(fee);

        Payment payment = PaymentFactory.createPayment(paymentType, fee);
        if(payment.process()){
            ticket.pay();
            activeTickets.remove(ticketId);
            System.out.println("Ticket resolved :"+ ticketId +" Fee:"+fee+ " At spot: "+ ticket.getSpot().getId());
            return true;
        }
        return false;
    }
}

public class Main {
    public static void main(String[] args) {
        ParkingLot lot = ParkingLot.getInstance("UBS");
        ParkingFloor f1 = new ParkingFloor("Floor-1");
        ParkingFloor f2 = new ParkingFloor("Floor-2");

        f1.addSpot(new Spot("f1-m1", SpotType.MOTORCYCLE));
        f1.addSpot(new Spot("f1-c1", SpotType.COMPACT));
        f1.addSpot(new Spot("f1-c2", SpotType.COMPACT));
        f1.addSpot(new Spot("f1-t1", SpotType.LARGE));

        f2.addSpot(new Spot("f2-m1", SpotType.MOTORCYCLE));
        f2.addSpot(new Spot("f2-c1", SpotType.COMPACT));
        f2.addSpot(new Spot("f2-c2", SpotType.COMPACT));
        f2.addSpot(new Spot("f2-t1", SpotType.LARGE));

        lot.addFloor(f1);
        lot.addFloor(f2);

        Vehicle car1 = new Car("MH-12");
        Vehicle car2 = new Car("MP-09");
        Vehicle bike = new Motorcycle("MH-12");
        Vehicle bike2 = new Motorcycle("MP-09");

        Ticket t1 = lot.parkVehicle(car1);
        Ticket t2 = lot.parkVehicle(bike);
        Ticket t3 = lot.parkVehicle(car2);
        Ticket t4 = lot.parkVehicle(bike2);
        if(t1 != null)
            lot.checkoutVehicle(t1.getTicketId(), PaymentType.UPI);
        if(t2 != null)
            lot.checkoutVehicle(t2.getTicketId(), PaymentType.CASH);
        if(t4 != null)
            lot.checkoutVehicle(t4.getTicketId(), PaymentType.UPI);
        if(t3 != null)
            lot.checkoutVehicle(t3.getTicketId(), PaymentType.CASH);


    }
}





















