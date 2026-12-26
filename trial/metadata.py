import json,sys
P,I="void*","jint"
sigs=[(P,[]),(I,[P,I,P]),(I,[P,I,P,I,P]),(I,[P,P]),(I,[P]*7),(I,[P,I,P,P]),(I,[P,I,I,P,P,P,P,P]),(I,[P,I,I,P,P])]
json.dump({"foreign":{"downcalls":[{"returnType":r,"parameterTypes":a,"options":{"captureCallState":True}} for r,a in sigs]}},open(sys.argv[1],"w"))
