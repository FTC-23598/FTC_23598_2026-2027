package org.firstinspires.ftc.teamcode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.CRServo;
public class Conveyor {
    public DcMotor conveyorMotor;
    //CRServo is used specifically for Continuous Rotation Servos
    public CRServo conveyorServo_One;
    public CRServo conveyorServo_Two;


    public void init(HardwareMap hwMap) {
        conveyorServo_One = hwMap.get(CRServo.class, "conveyor_servo_one");
        conveyorServo_Two = hwMap.get(CRServo.class, "conveyor_servo_two");
        conveyorMotor = hwMap.get(DcMotor.class, "conveyor_motor");
        conveyorServo_One.setDirection(DcMotorSimple.Direction.FORWARD);
        conveyorServo_Two.setDirection(DcMotorSimple.Direction.FORWARD);
    }
    //Specifically powers the Conveyor motor
    public void setPowerConveyorMotor(double power) {conveyorMotor.setPower(power);}

    //Contracts rod attached to allow balls [this is why the method is called allow()]
    public void allow_one() {conveyorServo_One.setPower(1.0);} //TODO: Label what these methods do. (Done)
    public void allow_two() {conveyorServo_Two.setPower(1.0);}
    //Deny pushes the rod attached to servo to a height were the balls can go through
    public void deny_one() {conveyorServo_One.setPower(0);}
    public void deny_two() {conveyorServo_Two.setPower(0);}
}
