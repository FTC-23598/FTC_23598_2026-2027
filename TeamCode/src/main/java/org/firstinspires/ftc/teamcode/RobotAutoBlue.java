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

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous public class RobotAutoBlue extends OpMode{
    private Follower follower; // What make the robot follow the path
    private final PoseFactory PFDeg = PoseFactory.degrees().mirrorX(70.75); // Lets us define angles more simply.

    Launcher Launcher = new Launcher();
    Conveyor Conveyor = new Conveyor();
    //This variable shows the desired launch RPM when shooting
    double LAUNCHERTARGETVELOCITY = (1250.0/28.0) * 60.0; // I don't know desired launch target (can be changed).
    //This variable shows the least amount of launch RPM for shooting
    // PoseFactory Degrees
    //Field offset is 15.6 inches
    private final Pose startPoseLaunchOne = PFDeg.of(58.8496, 9.1307, 90); // Starting position for LaunchOne (Should be changed)
    private final Pose controlPoseLaunchOne = PFDeg.of(8.2264, 110.3999, 90); // Point which you base the vertex of your curve on for LaunchOne (Should be changed)
    private final Pose endPoseLaunchOne = PFDeg.of(19.4687, 23.3176, 0); // Ending Position for LaunchOne (Should be changed)private final Pose endPoseLaunchTwo = PFDeg.of(0, 0, 0); // Starting position LaunchTwo (Should be changed)
    private Path park() { // This our first launching path
        return Paths.curve(startPoseLaunchOne, controlPoseLaunchOne, endPoseLaunchOne);
    }
    private Command AutoRoutine() {
        return sequential(
                instant(() -> Launcher.setVelocityLauncherMotor_One(LAUNCHERTARGETVELOCITY)),
                instant(() -> Launcher.setVelocityLauncherMotor_Two(LAUNCHERTARGETVELOCITY)),
                waitMs(5000),
                instant(() -> Launcher.setVelocityLauncherMotor_One(0)),
                instant(() -> Launcher.setVelocityLauncherMotor_Two(0)),
                follow(follower, park())
        );
    }

    @Override public void init() { // Initialization
        Scheduler.reset();
        follower = Constants.create(hardwareMap); // Lets the follower use our motors
        follower.setPose(startPoseLaunchOne);
        follower.update();
        Launcher.init(hardwareMap);
        Conveyor.init(hardwareMap);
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
        Launcher.setVelocityLauncherMotor_Two(0.0);
        Launcher.setVelocityLauncherMotor_One(0.0);
        Conveyor.setPowerConveyorMotor(0.0);
        Conveyor.deny_one();
        Conveyor.deny_two();
    }
}