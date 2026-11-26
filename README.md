# SUBARRAY-DE-SOMA-M-XIMA-

#V0
# Código
 
```java
public static int maxSub(int[] v, int n) {
    int melhor = v[0];
    for (int i = 0; i < n; i++) {
        for (int j = 0; j < n; j++) {
            if (j >= i) {
                int soma = 0;
                for (int k = i; k <= j; k++) {
                    soma = soma + v[k];
                }
                if (soma > melhor) {
                    melhor = soma;
                }
            }
        }
    }
    return melhor;
}
```
 
## Contagem de primitivas
 
*Pior caso: os dois if entram sempre. Laço aninhado multiplica: para cada volta do de fora, o de dentro roda inteiro (o k roda até n vezes).*
 
```
c1  -> v[0]           1
c2  -> melhor =       1
c3  -> i = 0          1
c4  -> i <            n + 1
c5  -> i++            n
c6  -> j = 0          n
c7  -> j <            n² + n
c8  -> j++            n²
c9  -> j >= i         n²
c10 -> soma = 0       n²
c11 -> k = i          n²
c12 -> k <=           n³ + n²
c13 -> k++            n³
c14 -> v[k]           n³
c15 -> soma +         n³
c16 -> soma =         n³
c17 -> soma > melhor  n²
c18 -> melhor =       n²
c19 -> return         1
```
 
## f(n)
 
f(n) = 1 + 1 + 1 + (n + 1) + n + n + (n² + n) + n² + n² + n² + n² + (n³ + n²) + n³ + n³ + n³ + n³ + n² + n² + 1
 
**f(n) = 5n³ + 8n² + 4n + 5**
