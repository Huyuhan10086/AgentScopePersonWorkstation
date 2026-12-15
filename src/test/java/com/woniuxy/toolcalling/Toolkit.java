package com.woniuxy.toolcalling;

import com.woniuxy.utils.juhe.WeatherGet;
import io.agentscope.core.tool.Tool;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;


public class Toolkit {
    // key是方法名,如果有@Tool注解，则使用注解上配置了的@Tool(name = "getWeather")这个就是key，value是注册的new WeatherGet对象
    // json的理解，可以知道，对象的信息，其实和LLM之间并没有传递。
    public static final Map<String,Object> tooltiks = new ConcurrentHashMap() ;
    public static void main(String[] args) throws InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        //1.注册方法，模拟代码底层的注册逻辑 自己写  AgentScope 官方注册工具的代码
        WeatherGet weatherGet = new WeatherGet();
        Toolkit toolkit = new Toolkit();
        toolkit.registerTool(weatherGet);
        //2. 我来讲的，提供一个函数，入参是方法名字符串，和实参！
        //3. 假设，这里的res是ai回复的消息：
        String res = """
                    {
                        "tool_calls": [
                          {
                            "function": {
                              "name": "getWeather",
                              "arguments": {
                                "city": "重庆"
                              }
                            }
                          }
                        ]
                    }
                """;
        //3.1 JSON解析
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode jsonNode = objectMapper.readTree(res); //JsonNode处理json最简单
        // 获取toolCalls节点
        JsonNode toolCalls = jsonNode.get("tool_calls");
        if (!toolCalls.isEmpty()) {
            //如果是null，说明，不是函数调用  函数结果必然是数组，里面不一定只有一个函数调用，可能会调用多次
            ArrayNode array = toolCalls.asArray();
            for (JsonNode function : array) {
                //获取 方法名和参数信息列表
                JsonNode functionOpt = function.get("function");//模型训练固定值
                // 取出name，和 arguments
                JsonNode methodName = functionOpt.get("name");
                JsonNode arguments = functionOpt.get("arguments");
                String result = toolkit.doMethod(methodName.asString(), arguments);
                System.out.println(result);
            }
        }

    }

    /**
     * 存入 Map中！但是要先检查这个类中有没有方法上有注解@Tool
     * @param weatherGet 对象以后执行方法要用啊！所以需要先存起来 Map的value就是这个对象，key是谁？ 下面json的name=get_current_weather
     *  "message": {
     *     "role": "assistant", # AI回复
     *     "content": "",
     *     "tool_calls": [  #函数调用
     *       {
     *         "function": {
     *           "name": "getWeather",  #方法名 key --->Map中取出对象！！因为只有对象才能调用方法
     *           "arguments": {
     *             "format": "摄氏度",  # 变量名:实参
     *             "location": "成都"
     *           }
     *         }
     *       }
     *     ]
     */
    private void registerTool(WeatherGet weatherGet) {
        //1.通过对象，获取类对象
        Class<? extends WeatherGet> weatherGetClass = weatherGet.getClass();
        //2.类对象获取所有方法: 含私有方法！反射是可以拿到私有属性，私有方法的！ Declared
        Method[] declaredMethods = weatherGetClass.getDeclaredMethods();
        //3.判断所有方法中，有没有@Tool注解，有一个，就必须注册到tooltiks中
        for (Method method : declaredMethods) {
            // 判断方法有没有注解，依次判断 @Tool
            Tool toolAnno = method.getAnnotation(Tool.class);
            //3.1 如果@Tool有配置属性name，则key为这个name的值，如果没有配置，则使用方法名字作为key。
            if (toolAnno != null){
                //如果存在工具，判断工具是否有name属性
                String name = toolAnno.name();
                // 非null和非空字符串
                if (name != null && !name.isEmpty()){
                    // name 是用来当作key
                    tooltiks.put(name,weatherGet);
                }else {
                    // 没有name属性，就只有方法名当作key
                    tooltiks.put(method.getName(),weatherGet);
                }
            }
        }
    }

    /**
     *
     * @param methodName
     * @param arguments  直接提供 json返回的参数和值
     *                  "arguments": {
     *      *             "format": "摄氏度",  # 变量名:实参
     *      *             "location": "成都"
     *      *           }
     * @return
     */
    private String doMethod(String methodName, JsonNode arguments) throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        //反射执行方法，并返回
        Object targetObj = tooltiks.get(methodName); //这个对象就是 可以用来做method.invoke(targetObj,参数)
        //必须判空
        if (targetObj == null){
            return "";
        }
        //反射获取类对象
        Class<?> aClass = targetObj.getClass();
        //类对象获取具体的method！  String形参数量和类型，在Map toolkits，中的value是会存储形参个数和类型
        Method method = aClass.getMethod(methodName, String.class);
        // 解析出 arguments 中传入的实参
        String city = arguments.get("city").asString();// 这个city 也是从 Map中取出来的。
        //反射函数执行
        return method.invoke(targetObj, city).toString();
    }

}