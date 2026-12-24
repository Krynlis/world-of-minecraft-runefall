import java.nio.file.*;
import java.util.*;
import com.google.gson.*;
import traben.entity_model_features.models.animation.*;
import traben.entity_model_features.models.animation.math.expression_tree.*;
class CheckClans{
 static void collect(JsonObject p,Set<String> ids){
  if(!ids.add(p.get("id").getAsString()))throw new AssertionError(p.get("id"));
  if(p.has("submodels"))for(var s:p.getAsJsonArray("submodels"))collect(s.getAsJsonObject(),ids);
 }
 public static void main(String[] args)throws Exception{
  // Match EMF's declared Fabric access widener for ModelPart in a disposable class loader.
  // This only affects the parser test. Game jars and Minecraft settings stay unchanged.
  if(args.length==1){
   var urls=Arrays.stream(System.getProperty("java.class.path").split(java.io.File.pathSeparator)).map(x->{
    try{return Path.of(x).toUri().toURL();}catch(Exception e){throw new RuntimeException(e);}
   }).toArray(java.net.URL[]::new);
   try(var cl=new java.net.URLClassLoader(urls,ClassLoader.getPlatformClassLoader()){
    protected Class<?> findClass(String name)throws ClassNotFoundException{
     if(name.equals("net.minecraft.client.model.geom.ModelPart")){
      try(var s=getResourceAsStream(name.replace('.','/')+".class")){
       var r=new org.objectweb.asm.ClassReader(s);var w=new org.objectweb.asm.ClassWriter(0);
       r.accept(new org.objectweb.asm.ClassVisitor(org.objectweb.asm.Opcodes.ASM9,w){
        public void visit(int ver,int flags,String k,String sig,String parent,String[] ii){
         super.visit(ver,flags&~org.objectweb.asm.Opcodes.ACC_FINAL,k,sig,parent,ii);
        }
       },0);
       byte[] d=w.toByteArray();return defineClass(name,d,0,d.length);
      }catch(Exception e){throw new ClassNotFoundException(name,e);}
     }
     return super.findClass(name);
    }
   }){
    Thread.currentThread().setContextClassLoader(cl);
    var m=cl.loadClass("CheckClans").getMethod("main",String[].class);m.setAccessible(true);
    m.invoke(null,(Object)new String[]{args[0],"test"});
   }
   return;
  }
  CheckPets.main(args);
  var vr=traben.entity_model_features.models.animation.math.variables.VariableRegistry.getInstance();
  for(String variable:new String[]{"age","limb_swing","limb_speed"}){
   if(!vr.singletonASMVariablesFloat.containsKey(variable))throw new AssertionError(variable);
   vr.registerSimpleFloatVariable("sample_"+variable,"test",()->0.35f);
  }
  int n=0;
  try(var stream=Files.list(Path.of(args[0]))){
   for(var f:stream.filter(x->x.toString().endsWith(".jem")).toList()){
    var j=JsonParser.parseString(Files.readString(f)).getAsJsonObject().getAsJsonArray("models");
    Set<String> ids=new HashSet<>();
    for(var q:j)collect(q.getAsJsonObject(),ids);
    for(var q:j)if(q.getAsJsonObject().has("animations")){
     try(var ctx=new AnimSetupContext(f.getFileName().toString(),new OldEMFAnimationHandler(f.toString()),new HashMap<>())){
      for(var a:q.getAsJsonObject().getAsJsonArray("animations"))for(var entry:a.getAsJsonObject().entrySet()){
       ctx.animKey=entry.getKey();
       if(!ids.contains(ctx.animKey.split("\\.")[0]))throw new AssertionError(ctx.animKey);
       String input=entry.getValue().getAsString().replaceAll("age|limb_speed|limb_swing","sample_$0");
       var exp=MathExpressionParser.getOptimizedExpression(input,false,ctx);
       if(exp==null||exp==MathExpressionParser.NULL_EXPRESSION)throw new AssertionError(entry);
       n++;
      }
     }
    }
   }
  }
  System.out.println("EMF animation expressions "+n);
 }
}
