package org.firstinspires.ftc.teamcode;
import com.pedropathing.api.Paths;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.pedropathing.follower.Follower;
import com.pedropathing.paths.Path;
import com.pedropathing.math.Pose;
import com.pedropathing.api.PoseFactory;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous public class AutoTestRed extends OpMode{
    private Follower follower; // What make the robot follow the path
    private final PoseFactory PFDeg = PoseFactory.degrees(); // Lets us define angles more simply.
    private DcMotorEx launcher = null;
    private CRServo windmillServo = null;
    private DcMotor intake = null;
    private CRServo rightIntakeServo = null;
    private CRServo leftIntakeServo = null;

    private final Pose startPoseLaunchOne = PFDeg.of(42.7302, 11.533, 62); // Starting position for LaunchOne (Should be changed)
    private final Pose endPoseLaunchOne = PFDeg.of(11.4274, 47.3663, 180); // Ending Position for LaunchOne (Should be changed)
    private Path LaunchOne() { // This our first launching path
        return Paths.line(startPoseLaunchOne, endPoseLaunchOne).linear(startPoseLaunchOne, endPoseLaunchOne);
    }
    private Command AutoRoutine() {
        return sequential(
                instant(() -> launcher.setVelocity(1250)),
                instant(() -> windmillServo.setPower(-1)),
                waitMs(2000),
                instant(() -> windmillServo.setPower(0)),
                follow(follower, LaunchOne()),
                instant(() -> leftIntakeServo.setPower(1)),
                instant(() -> rightIntakeServo.setPower(1)),
                instant(() -> intake.setPower(-1)),
                waitMs(2500),
                instant(() -> leftIntakeServo.setPower(0)),
                instant(() -> rightIntakeServo.setPower(0)),
                instant(() -> windmillServo.setPower(0)),
                instant(() -> intake.setPower(0)),
                instant(() -> launcher.setVelocity(0))
        );
    }

    @Override public void init() { // Initialization
        Scheduler.reset();
        follower = Constants.create(hardwareMap); // Lets the follower use our motors
        follower.setPose(startPoseLaunchOne);
        follower.update();
        launcher = hardwareMap.get(DcMotorEx.class, "launcher");
        windmillServo = hardwareMap.get(CRServo.class, "windmillServo");
        intake = hardwareMap.get(DcMotor.class, "intake");
        leftIntakeServo = hardwareMap.get(CRServo.class, "leftIntakeServo");
        rightIntakeServo = hardwareMap.get(CRServo.class, "rightIntakeServo");
        rightIntakeServo.setDirection(DcMotorSimple.Direction.REVERSE);
    }
    @Override public void start() { // Where we play our auto routine
        schedule(AutoRoutine());
    }
    @Override public void loop() { // Where we constantly update and execute our code
        follower.update();
        Scheduler.execute();
    }
    @Override public void stop() {
        Scheduler.reset();
    }
}
