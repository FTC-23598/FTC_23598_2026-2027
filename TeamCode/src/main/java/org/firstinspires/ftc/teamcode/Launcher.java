package org.firstinspires.ftc.teamcode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
public class Launcher {
    //DcMotorEx lets us use setVelocity(), which sets the velocity to the desired amount.
    public DcMotorEx LauncherMotor_One;
    public DcMotorEx LauncherMotor_Two;

    public void init(HardwareMap hwMap) {
        LauncherMotor_One = hwMap.get(DcMotorEx.class, "launcher_one");
        LauncherMotor_Two = hwMap.get(DcMotorEx.class, "launcher_two");
        //Sets in velocity mode
        LauncherMotor_One.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        LauncherMotor_Two.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        LauncherMotor_One.setDirection(DcMotorSimple.Direction.REVERSE);
        LauncherMotor_Two.setDirection(DcMotorSimple.Direction.FORWARD);
        LauncherMotor_One.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(1.5, 0, 0.1, 12.1)); //Should be changed
    }
    //TODO: You never tell the motor to run in velocity mode. Take a look at the StarterbotTeleopMecanum code to find the right line. (Done)
    //Specifically sets velocity for the Launcher motor
    public void setVelocityLauncherMotor_One(double velocityRPM) {
        LauncherMotor_One.setVelocity(velocityRPM/60 * 28); //Converts RPM to TPS (Ticks Per Second to the motor
    }
    public void setVelocityLauncherMotor_Two(double velocityRPM) {
        LauncherMotor_Two.setVelocity(velocityRPM/60 * 28); //Converts RPM to TPS (Ticks Per Second to the motor
    }
    //TODO: You have the variable name as "power", but you are setting velocity, not power. These are two very different things, like the gas pedal and the speedometer in a car. (Done)
    // TODO: Determine what units velocity is in and see if you want to do a unit conversion. (Done)
    //Gets velocity for the Launcher motor
    public double getVelocityLauncher_One() {return ((LauncherMotor_One.getVelocity()/28) * 60);}
    public double getVelocityLauncher_Two() {return ((LauncherMotor_Two.getVelocity()/28) * 60);}// Returns launcher velocity in RPM
}