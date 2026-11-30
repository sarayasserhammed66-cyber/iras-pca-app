package iris.pca;

import iris.aop.Dogrula;
import iris.aop.HataYonet;
import iris.aop.Logla;
import iris.aop.MetrikTopla;
import iris.aop.Zamanla;

/** PCA'nın matematiksel adımları. */
public interface PcaMotoru {

    @HataYonet @Logla @Dogrula @Zamanla @MetrikTopla
    double[] ortalama(double[][] x);

    @HataYonet @Logla @Dogrula @Zamanla @MetrikTopla
    double[][] kovaryansMatrisi(double[][] x);

    @HataYonet @Logla @Dogrula @Zamanla @MetrikTopla
    OzAyrisim ozdegerAyristirmasi(double[][] kovaryans);

    @HataYonet @Logla @Dogrula @Zamanla @MetrikTopla
    double[][] izdusum(double[][] x, double[][] bilesenler);
}