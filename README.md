# WCPCC 子系统练习 · Hanger

[学生填空版](https://github.com/daisir035/WCPCC-Hanger/tree/main) · [完整答案](https://github.com/daisir035/WCPCC-Hanger/tree/solution) · [下载答案 ZIP](https://github.com/daisir035/WCPCC-Hanger/archive/refs/heads/solution.zip)

用 Java、WPILib 2026.2.1 和 Phoenix 6 控制一个模拟伸缩机构。按下方向键时，命令向 TalonFX 发送位置目标，电机输出电压驱动物理模型，模型再把转子位置和速度反馈给控制器。**仅限桌面仿真，禁止部署到实机。**

## 1. 从一次按键读懂工程

从 [Robot.java](src/main/java/frc/robot/Robot.java) 的周期调度开始，找到 [RobotContainer.java](src/main/java/frc/robot/RobotContainer.java) 的按键绑定入口，再看 [Hanger.java](src/main/java/frc/robot/subsystems/Hanger.java) 如何管理目标和反馈。[HangerSim.java](src/main/java/frc/robot/subsystems/HangerSim.java) 已提供无重力的 WPILib 物理模型，无需修改。

本练习参考 WCP 2026 的 [按键绑定](https://github.com/wcpllc/2026CompetitiveConcept/blob/404ffa1369adf7acdb47d12fe9504675c5c7a356/src/main/java/frc/robot/RobotContainer.java#L103-L104) 和 [位置命令](https://github.com/wcpllc/2026CompetitiveConcept/blob/404ffa1369adf7acdb47d12fe9504675c5c7a356/src/main/java/frc/robot/subsystems/Hanger.java#L97-L114)。以下参数只用于本练习。

## 2. 补全 11 处 TODO

前 10 处在 `Hanger.java`，最后一处在 `RobotContainer.java`。保留测试和仿真模型。

| TODO | 任务 | 验收条件 |
| --- | --- | --- |
| 1 | 创建配置 | 用新建的 TalonFXConfiguration 替换 null，删除占位判断 |
| 2 | MotorOutput | Brake 模式，CounterClockwise_Positive 为正方向 |
| 3 | CurrentLimits | 将定子电流限制设为 60 A 并启用 |
| 4 | Slot0 | kP = 1.8，kI = 0，kD = 0.03 |
| 5 | 应用配置 | 调用电机配置器的 apply，检查返回状态，失败时报告错误 |
| 6 | Position | HOMED、EXTEND_HOPPER、HANGING、HUNG 分别为 0、2、6、0.2 英寸 |
| 7 | motorAngle() | 每圈伸出 0.5 英寸，用 INCHES_PER_TURN 换算，返回 Angle。6 英寸应对应 12 圈 |
| 8 | set() | 保存英寸目标，用现有 PositionVoltage 请求发送电机角度，保留实际反馈 |
| 9 | isExtensionWithinTolerance() | 伸出和收回时，绝对误差均应在 ≤ 0.10 英寸时判定到位 |
| 10 | positionCommand() | 创建命令时保持状态不变。调度后写一次目标，等待到位，全程占用 Hanger |
| 11 | bindHanger() | 用 onTrue 将上键绑定到 HANGING，下键绑定到 HUNG |

## 3. 编译和自测

用 WPILib 2026 和 Java 17 打开仓库根目录。首次运行需要联网下载依赖。

| 操作 | Windows PowerShell | macOS / Linux |
| --- | --- | --- |
| 编译工程和测试代码 | `.\gradlew.bat clean assemble testClasses` | `bash gradlew clean assemble testClasses` |
| 完整构建并运行测试 | `.\gradlew.bat build` | `bash gradlew build` |
| 桌面仿真 | `.\gradlew.bat simulateJava` | `bash gradlew simulateJava` |

初始工程应能编译。填空前测试会失败，完成后 [5 项测试](src/test/java/frc/robot/subsystems/HangerTest.java) 都应通过。自动测试无需手柄。

仿真时把 Xbox 手柄设为 Joystick 0，启用 Teleop。在 SmartDashboard 观察 `Hanger/Target (in)`、`Hanger/Feedback (in)` 和 `Hanger/At target`。

在仿真 GUI 的 NetworkTables 菜单打开 SmartDashboard，查看 Hanger 下的数值。用 AdvantageScope 连接本地仿真，在 Mechanism 标签页拖入 `/SmartDashboard/Hanger/View`，左侧橙色杆表示目标，右侧青色杆表示实际伸出长度。将 `Error (in)` 和 `Motor (V)` 拖入折线图，观察接近目标时误差与电压的变化。没有实体手柄时，可在仿真 Driver Station 中把键盘映射到 Joystick 0 的 POV 上、下方向。

1. 初始目标和反馈均为 2 英寸。点按上键，目标立即变为 6 英寸，反馈逐步接近。松开按键后动作继续。
2. 伸出途中点按下键，旧命令被打断，目标变为 0.2 英寸，机构转为收回。
3. 进入容差范围后命令结束，电机仍保留目标。

## 4. 提交内容

提交改好的 `Hanger.java` 和 `RobotContainer.java`，并简答以下问题。

1. 为什么 set 不能直接修改反馈？如果把 6 英寸直接作为 6 圈发送，机构会移动到哪里？
2. 为什么松开上键不会取消命令，而点按下键可以打断它？
