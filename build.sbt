ThisBuild / scalaVersion := "2.13.18"

val chiselVersion = "7.17.0"

lazy val root = (project in file("."))
  .settings(
    name := "simple_fsm",
    libraryDependencies ++= Seq(
      "org.chipsalliance" %% "chisel"    % chiselVersion,
      "org.scalatest"     %% "scalatest" % "3.2.20" % Test
    ),
    addCompilerPlugin("org.chipsalliance" % "chisel-plugin" % chiselVersion cross CrossVersion.full),
    scalacOptions ++= Seq("-language:reflectiveCalls", "-deprecation", "-feature"),
    // NextState.scala is still a work in progress, so it's not built yet.
    Compile / unmanagedSources / excludeFilter := HiddenFileFilter || "NextState.scala"
  )
