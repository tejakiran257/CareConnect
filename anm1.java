interface a{
    public double cell(int degree);
}
class teja implements a{
    int degree;
    public double cell(int degree){
        return degree/1;
    }
}
class anm1{
    public static void main(String args[]){
        teja s=new teja();
        s.degree=5;
        System.out.print("Your degree is "+s.cell(s.degree));
    }
}