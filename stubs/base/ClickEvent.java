package net.minecraft.event; public class ClickEvent {public enum Action{RUN_COMMAND}public static String command; public ClickEvent(Action a,String c){command=c;}}
