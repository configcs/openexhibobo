package client.util;

import client.minecraft.ShaderExpressionValue;

public interface BooleanExpression extends ShaderExpressionValue {
   boolean evaluate();
}
