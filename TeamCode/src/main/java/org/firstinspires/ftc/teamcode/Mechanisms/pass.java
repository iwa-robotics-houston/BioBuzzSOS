package org.firstinspires.ftc.teamcode.Mechanisms;


import com.qualcomm.robotcore.hardware.DcMotor;

import com.qualcomm.robotcore.hardware.HardwareMap;

public class pass {
    DcMotor passThrough;

    public void init(HardwareMap hwMap){
        passThrough = hwMap.get(DcMotor.class, "pass");
        passThrough.setDirection(DcMotor.Direction.FORWARD);
    }


    public void eatEm(){
        passThrough.setPower(1.0);
    }

    public void releaseEm(){
        passThrough.setPower(-1.0);
    }
}
