package org.firstinspires.ftc.teamcode;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import com.pedropathing.api.PoseFactory;
@TeleOp(name = "RobotTeleOp", group = "Robot")
public class RobotTeleOp extends LinearOpMode {

    // CONSTRUCTORS

    Intake Intake = new Intake();
    Conveyor Conveyor = new Conveyor();
    Launcher Launcher = new Launcher();
    private final PoseFactory PFDeg = PoseFactory.degrees();


    public void runOpMode() {
        // VARIABLES

        //This variable shows the desired launch RPM when shooting
        double LAUNCHERTARGETVELOCITY = (1250.0 / 28.0) * 60.0; // I don't know desired launch target (can be changed).
        //This variable shows the least amount of launch RPM for shooting
        double LAUNCHERMINVELOCITY = (1200.0 / 28.0) * 60.0; // I don't know desired launch target (can be changed).
        //Last button state either true or false
        boolean lastButtonState = false;
        //Decides if you should set launch or not
        boolean setLaunch = false;
        //Finds value of IntakeConveyorPower

        //INITIALIZATION

        Intake.init(hardwareMap);
        Conveyor.init(hardwareMap);
        Launcher.init(hardwareMap);

        /*
        Limelight3A limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(0);
        limelight.start();
        limelight.setPollRateHz(100);
         */
        Follower follower = Constants.create(hardwareMap);
        follower.setPose(PFDeg.of(0, 0, 0));
        follower.update();

        //This shows the status of our robot
        //On-screen instructions
        telemetry.addLine("The left joystick sets the robot direction");
        telemetry.addLine("Moving the right joystick left and right turns the robot");
        telemetry.addLine("Press A to reset Yaw");
        telemetry.addLine("Press right bumper to prepare velocity and again to stop");
        telemetry.addLine("Hold B to launch");
        telemetry.addLine("Use right trigger to intake and feed balls into launcher");
        telemetry.addLine("Use left trigger to outtake and spit balls out of conveyor");

        waitForStart();
        while (opModeIsActive()) {

            //VARIABLES
            double forward = -gamepad1.left_stick_y;
            double strafe = -gamepad1.left_stick_x;
            double turn = -gamepad1.right_stick_x;

            // This variable uses both the triggers to intake, outtake, and move the pollen farther out or in.
            // The special thing about this is that you can control how much power you want to use since we use analog triggers.
            double intakeConveyorPower = gamepad1.right_trigger - gamepad1.left_trigger;
            //Current button state either true or false
            boolean currentButtonState = gamepad1.right_bumper;
            /*
            Since our conveyor motor is not defined in this class, we have to make a specific method in the class which has the motor.
            The method called setPowerConveyorMotor uses another method called setPower, a method used to set the power of what you desire (mostly motors and servos).
            We created a parameter that is inputted into the setPower method which will be outputted into the setPowerConveyorMotor.
            We made the parameter value IntakeConveyorPower which is outputted into setPowerConveyorMotor which is outputted into the motor.
             */
            //Toggle switch mechanisim incase you acidently press shooting button

            // LAUNCHING/CONVEYOR/INTAKE

            if (currentButtonState && !lastButtonState) {
                setLaunch = !setLaunch;
            }
            lastButtonState = currentButtonState;
            //When the right bumper is pressed, you start to spinning the launcher up, if the right bumper isn't pressed or pressed again, then it stops spinning up
            if (setLaunch) {
                Launcher.setVelocityLauncherMotor_One(LAUNCHERTARGETVELOCITY);
                Launcher.setVelocityLauncherMotor_Two(LAUNCHERTARGETVELOCITY);
            } else {
                Launcher.setVelocityLauncherMotor_One(0);
                Launcher.setVelocityLauncherMotor_Two(0);
            }
            //When the Launcher reaches the desired velocity and the designated button is pressed, it uses the allow() method to let the balls shoot.
            //Because of our drum design, we'll also empty out the whole entire system by setting the conveyor motor power to 1 which feeds all balls into the conveyor.
            if (gamepad1.b && Launcher.getVelocityLauncher_One() > LAUNCHERMINVELOCITY && Launcher.getVelocityLauncher_Two() > LAUNCHERMINVELOCITY) {
                Conveyor.allow_one();
                Conveyor.allow_two();
                Conveyor.setPowerConveyorMotor(1);
                Intake.setPowerIntakeMotor(0);
            } else {
                Conveyor.deny_one();
                Conveyor.deny_two();
                Conveyor.setPowerConveyorMotor(intakeConveyorPower);
                Intake.setPowerIntakeMotor(intakeConveyorPower);
            }

            // DRIVETRAIN

                if (gamepad1.a) {
                    Pose currentPose = follower.pose();
                    follower.setPose(new Pose(currentPose.x(), currentPose.y(), 0));
                }
                /*
                if (gamepad1.left_bumper) {
                    LLResult result = limelight.getLatestResult();

                    if (result != null && result.isValid()) {
                        double tx = result.getTx();
                        // Moves the robot to cancel offset
                        strafe = tx * kP_STRAFE;
                    }
                }
                 */
                    DrivePowers powers = ManualDrive.fieldCentric(
                            forward,
                            strafe,
                            turn,
                            follower.pose().heading()
                    );
                    follower.manual(powers);
                    follower.update();
                    telemetry.addData("Intaking", intakeConveyorPower > 0);
                    telemetry.addData("Outtaking", intakeConveyorPower < 0);
                    telemetry.addData("Launcher RPM", Launcher.getVelocityLauncher_One());
                    telemetry.addData("Ready to Shoot (True means yes)", Launcher.getVelocityLauncher_One() > LAUNCHERMINVELOCITY);
                    telemetry.addData("Conveyor Intaking", intakeConveyorPower > 0);
                    telemetry.addData("Conveyor Outtaking", intakeConveyorPower  < 0);
                    telemetry.update();
                // TODOS (DONE)

                //TODO: Don't forget to add comments that describe what this method does! This is a clever little control algorithm that simplifies the code significantly, but describe it so you and others can understand what it does. (Done)
                //TODO: Describe what this method does. The name alone isn't clear.(Done)
                //TODO: Make a launcher sub-class that has methods that control the speed of the flywheel (Done)
                //TODO: Use the launcher class and the Conveyor class together to only allow the launch when the flywheel is up to speed. (Done)
                //TODO: Don't forget to add comments that describe what this variable does! (Done)
                //TODO: Create a "Conveyor" helper class (similar to intake) that contains a motor that runs with the intake and a servo (Done)
                //TODO: Add telemetry that describe what the state of the robot is. For example, are we intaking or outtaking? Is the conveyor allowed to run, or no? (Done)
                //TODO: List what units these velocities are in. You may need to do some research on the motor that is being used to find out. (Done)

                // TODOS (INCOMPLETE)
        }
    }
}