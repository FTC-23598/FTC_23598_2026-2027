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
import com.qualcomm.robotcore.hardware.DcMotorEx;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous public class AutoTestBlue
        extends OpMode{
    private Follower follower; // What make the robot follow the path
    private final PoseFactory PFDeg = PoseFactory.degrees(); // Lets us define angles more simply.
    private DcMotorEx launcher = null;
    private CRServo windmillServo = null;

    //This variable shows the desired launch RPM when shooting
    //Field offset is 15.6 inches
    private final Pose startPoseLaunchOne = PFDeg.of(56, 8, 90); // Starting position for LaunchOne (Should be changed)
    private final Pose controlPoseLaunchOne = PFDeg.of(8.82, 29.92, 90); // Point which you base the vertex of your curve on for LaunchOne (Should be changed)
    private final Pose endPoseLaunchOne = PFDeg.of(56.3, 48, 90); // Ending Position for LaunchOne (Should be changed)
    private Path LaunchOne() { // This our first launching path
        return Paths.curve(startPoseLaunchOne, controlPoseLaunchOne, endPoseLaunchOne).constant(endPoseLaunchOne);
    }
    private Command AutoRoutine() {
        return sequential(
                parallel(
                        instant(() -> launcher.setVelocity(1250)),
                        follow(follower, LaunchOne())
                ),
                instant(() -> windmillServo.setPower(-1)),
                waitMs(4000),
                instant(() -> windmillServo.setPower(0)),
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
