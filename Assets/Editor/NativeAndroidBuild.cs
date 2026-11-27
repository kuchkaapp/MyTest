using UnityEditor;
using UnityEditor.SceneManagement;
using UnityEngine;
using UnityEngine.SceneManagement;
using UnityEditor.Build.Reporting;
using System.IO;
public static class NativeAndroidBuild {
 [MenuItem("NumberGame/Build Universal Android APK")]
 public static void BuildUniversalAPK(){
  EditorUserBuildSettings.SwitchActiveBuildTarget(BuildTargetGroup.Android,BuildTarget.Android);
  PlayerSettings.companyName="NumberGame Studio";PlayerSettings.productName="NumberGame";
  PlayerSettings.SetApplicationIdentifier(BuildTargetGroup.Android,"com.numbergame.native");
  PlayerSettings.bundleVersion="1.0.0";PlayerSettings.Android.bundleVersionCode=1;
  PlayerSettings.Android.minSdkVersion=AndroidSdkVersions.AndroidApiLevel23;
  PlayerSettings.Android.targetArchitectures=AndroidArchitecture.ARMv7|AndroidArchitecture.ARM64|AndroidArchitecture.X86_64;
  PlayerSettings.SetScriptingBackend(BuildTargetGroup.Android,ScriptingImplementation.IL2CPP);
  PlayerSettings.defaultInterfaceOrientation=UIOrientation.Portrait;
  var scene=EditorSceneManager.NewScene(NewSceneSetup.EmptyScene,NewSceneMode.Single);
  var go=new GameObject("NumberGame");go.AddComponent<NumberGame>();
  Directory.CreateDirectory("Assets/Scenes");EditorSceneManager.SaveScene(scene,"Assets/Scenes/NumberGame.unity");
  var opts=new BuildPlayerOptions{scenes=new[]{"Assets/Scenes/NumberGame.unity"},locationPathName="Build/NumberGame-Universal.apk",target=BuildTarget.Android,options=BuildOptions.None};
  Directory.CreateDirectory("Build");var report=BuildPipeline.BuildPlayer(opts);
  if(report.summary.result!=BuildResult.Succeeded)throw new System.Exception("Android build failed: "+report.summary.result);
 }
}
