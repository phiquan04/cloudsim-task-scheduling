package utils;

import FCFS.FCFSDatacenterBroker;
import RoundRobin.RoundRobinDatacenterBroker;
import SJF.SJFDatacenterBroker;
import PSO.PSO;
import PSO.PSODatacenterBroker;
import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import utils.Constants;
import utils.DatacenterCreator;
import utils.GenerateMatrices;
import utils.ResultAnalyzer;

import java.text.DecimalFormat;
import java.util.Calendar;
import java.util.LinkedList;
import java.util.List;

/**
 * Class chính để chạy và so sánh các thuật toán lập lịch
 */
public class MainComparison {

    private static Datacenter[] datacenter;
    private static double[][] commMatrix;
    private static double[][] execMatrix;

    private static List<Vm> createVM(int userId, int vms) {
        LinkedList<Vm> list = new LinkedList<Vm>();

        // VM Parameters
        long size = 10000; // image size (MB)
        int ram = 512; // vm memory (MB)
        int mips = 250;
        long bw = 1000;
        int pesNumber = 1; // number of cpus
        String vmm = "Xen"; // VMM name

        // create VMs
        Vm[] vm = new Vm[vms];

        for (int i = 0; i < vms; i++) {
            vm[i] = new Vm(datacenter[i].getId(), userId, mips, pesNumber, ram, bw, size, vmm,
                    new CloudletSchedulerSpaceShared());
            list.add(vm[i]);
        }

        return list;
    }

    private static List<Cloudlet> createCloudlet(int userId, int cloudlets, int idShift) {
        LinkedList<Cloudlet> list = new LinkedList<Cloudlet>();

        // cloudlet parameters
        long fileSize = 300;
        long outputSize = 300;
        int pesNumber = 1;
        UtilizationModel utilizationModel = new UtilizationModelFull();

        Cloudlet[] cloudlet = new Cloudlet[cloudlets];

        for (int i = 0; i < cloudlets; i++) {
            int dcId = (int) (Math.random() * Constants.NO_OF_DATA_CENTERS);
            long length = (long) (1e3 * (commMatrix[i][dcId] + execMatrix[i][dcId]));
            cloudlet[i] = new Cloudlet(idShift + i, length, pesNumber, fileSize, outputSize, utilizationModel,
                    utilizationModel, utilizationModel);
            cloudlet[i].setUserId(userId);
            cloudlet[i].setVmId(dcId + 2);
            list.add(cloudlet[i]);
        }
        return list;
    }

    private static List<Cloudlet> createCloudletWithMapping(int userId, int cloudlets, int idShift, double[] mapping) {
        LinkedList<Cloudlet> list = new LinkedList<Cloudlet>();

        // cloudlet parameters
        long fileSize = 300;
        long outputSize = 300;
        int pesNumber = 1;
        UtilizationModel utilizationModel = new UtilizationModelFull();

        Cloudlet[] cloudlet = new Cloudlet[cloudlets];

        for (int i = 0; i < cloudlets; i++) {
            int dcId = (int) mapping[i];
            long length = (long) (1e3 * (commMatrix[i][dcId] + execMatrix[i][dcId]));
            cloudlet[i] = new Cloudlet(idShift + i, length, pesNumber, fileSize, outputSize, utilizationModel,
                    utilizationModel, utilizationModel);
            cloudlet[i].setUserId(userId);
            list.add(cloudlet[i]);
        }
        return list;
    }

    private static double calcMakespan(List<Cloudlet> list) {
        double makespan = 0;
        double[] dcWorkingTime = new double[Constants.NO_OF_DATA_CENTERS];

        for (int i = 0; i < list.size(); i++) {
            int dcId = list.get(i).getVmId() % Constants.NO_OF_DATA_CENTERS;
            if (dcWorkingTime[dcId] != 0)
                --dcWorkingTime[dcId];
            
            // Tính execution time và communication time cho cloudlet
            int cloudletIndex = list.get(i).getCloudletId();
            if (cloudletIndex < execMatrix.length) {
                dcWorkingTime[dcId] += execMatrix[cloudletIndex][dcId] + commMatrix[cloudletIndex][dcId];
            } else {
                dcWorkingTime[dcId] += list.get(i).getActualCPUTime();
            }
            makespan = Math.max(makespan, dcWorkingTime[dcId]);
        }
        return makespan;
    }

    /**
     * Chạy FCFS scheduler
     */
    private static SchedulerResult runFCFS() {
        try {
            Log.printLine("\n" + "=".repeat(80));
            Log.printLine("CHẠY FCFS SCHEDULER");
            Log.printLine("=".repeat(80));

            int num_user = 1;
            Calendar calendar = Calendar.getInstance();
            boolean trace_flag = false;

            CloudSim.init(num_user, calendar, trace_flag);

            // Create Datacenters
            datacenter = new Datacenter[Constants.NO_OF_DATA_CENTERS];
            for (int i = 0; i < Constants.NO_OF_DATA_CENTERS; i++) {
                datacenter[i] = DatacenterCreator.createDatacenter("Datacenter_" + i);
            }

            // Create Broker
            FCFSDatacenterBroker broker = new FCFSDatacenterBroker("FCFS_Broker");
            int brokerId = broker.getId();

            // Create VMs and Cloudlets
            List<Vm> vmList = createVM(brokerId, Constants.NO_OF_DATA_CENTERS);
            List<Cloudlet> cloudletList = createCloudlet(brokerId, Constants.NO_OF_TASKS, 0);

            broker.submitVmList(vmList);
            broker.submitCloudletList(cloudletList);

            // Start simulation
            CloudSim.startSimulation();

            // Get results
            List<Cloudlet> resultList = broker.getCloudletReceivedList();

            CloudSim.stopSimulation();

            double makespan = calcMakespan(resultList);
            
            Log.printLine("\nFCFS Makespan: " + makespan);
            Log.printLine("=".repeat(80) + "\n");

            return new SchedulerResult("FCFS", resultList, makespan);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Chạy Round Robin scheduler
     */
    private static SchedulerResult runRoundRobin() {
        try {
            Log.printLine("\n" + "=".repeat(80));
            Log.printLine("CHẠY ROUND ROBIN SCHEDULER");
            Log.printLine("=".repeat(80));

            int num_user = 1;
            Calendar calendar = Calendar.getInstance();
            boolean trace_flag = false;

            CloudSim.init(num_user, calendar, trace_flag);

            // Create Datacenters
            datacenter = new Datacenter[Constants.NO_OF_DATA_CENTERS];
            for (int i = 0; i < Constants.NO_OF_DATA_CENTERS; i++) {
                datacenter[i] = DatacenterCreator.createDatacenter("Datacenter_" + i);
            }

            // Create Broker
            RoundRobinDatacenterBroker broker = new RoundRobinDatacenterBroker("RR_Broker");
            int brokerId = broker.getId();

            // Create VMs and Cloudlets
            List<Vm> vmList = createVM(brokerId, Constants.NO_OF_DATA_CENTERS);
            List<Cloudlet> cloudletList = createCloudlet(brokerId, Constants.NO_OF_TASKS, 0);

            broker.submitVmList(vmList);
            broker.submitCloudletList(cloudletList);

            // Start simulation
            CloudSim.startSimulation();

            // Get results
            List<Cloudlet> resultList = broker.getCloudletReceivedList();

            CloudSim.stopSimulation();

            double makespan = calcMakespan(resultList);
            
            Log.printLine("\nRound Robin Makespan: " + makespan);
            Log.printLine("=".repeat(80) + "\n");

            return new SchedulerResult("Round Robin", resultList, makespan);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Chạy SJF scheduler
     */
    private static SchedulerResult runSJF() {
        try {
            Log.printLine("\n" + "=".repeat(80));
            Log.printLine("CHẠY SJF SCHEDULER");
            Log.printLine("=".repeat(80));

            int num_user = 1;
            Calendar calendar = Calendar.getInstance();
            boolean trace_flag = false;

            CloudSim.init(num_user, calendar, trace_flag);

            // Create Datacenters
            datacenter = new Datacenter[Constants.NO_OF_DATA_CENTERS];
            for (int i = 0; i < Constants.NO_OF_DATA_CENTERS; i++) {
                datacenter[i] = DatacenterCreator.createDatacenter("Datacenter_" + i);
            }

            // Create Broker
            SJFDatacenterBroker broker = new SJFDatacenterBroker("SJF_Broker");
            int brokerId = broker.getId();

            // Create VMs and Cloudlets
            List<Vm> vmList = createVM(brokerId, Constants.NO_OF_DATA_CENTERS);
            List<Cloudlet> cloudletList = createCloudlet(brokerId, Constants.NO_OF_TASKS, 0);

            broker.submitVmList(vmList);
            broker.submitCloudletList(cloudletList);

            // Start simulation
            CloudSim.startSimulation();

            // Get results
            List<Cloudlet> resultList = broker.getCloudletReceivedList();

            CloudSim.stopSimulation();

            double makespan = calcMakespan(resultList);
            
            Log.printLine("\nSJF Makespan: " + makespan);
            Log.printLine("=".repeat(80) + "\n");

            return new SchedulerResult("SJF", resultList, makespan);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Chạy PSO scheduler
     */
    private static SchedulerResult runPSO() {
        try {
            Log.printLine("\n" + "=".repeat(80));
            Log.printLine("CHẠY PSO SCHEDULER");
            Log.printLine("=".repeat(80));

            int num_user = 1;
            Calendar calendar = Calendar.getInstance();
            boolean trace_flag = false;

            CloudSim.init(num_user, calendar, trace_flag);

            // Create Datacenters
            datacenter = new Datacenter[Constants.NO_OF_DATA_CENTERS];
            for (int i = 0; i < Constants.NO_OF_DATA_CENTERS; i++) {
                datacenter[i] = DatacenterCreator.createDatacenter("Datacenter_" + i);
            }

            // Create Broker
            PSODatacenterBroker broker = new PSODatacenterBroker("PSO_Broker");
            int brokerId = broker.getId();

            // Chạy PSO để lấy mapping tối ưu
            PSO psoScheduler = new PSO();
            double[] mapping = psoScheduler.run();

            // Create VMs and Cloudlets với mapping từ PSO
            List<Vm> vmList = createVM(brokerId, Constants.NO_OF_DATA_CENTERS);
            List<Cloudlet> cloudletList = createCloudletWithMapping(brokerId, Constants.NO_OF_TASKS, 0, mapping);

            broker.submitVmList(vmList);
            broker.setMapping(mapping);
            broker.submitCloudletList(cloudletList);

            // Start simulation
            CloudSim.startSimulation();

            // Get results
            List<Cloudlet> resultList = broker.getCloudletReceivedList();

            CloudSim.stopSimulation();

            double makespan = calcMakespan(resultList);
            
            Log.printLine("\nPSO Makespan: " + makespan);
            Log.printLine("=".repeat(80) + "\n");

            return new SchedulerResult("PSO", resultList, makespan);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void main(String[] args) {
        Log.printLine("BẮT ĐẦU SO SÁNH CÁC THUẬT TOÁN LẬP LỊCH\n");

        // Generate matrices một lần cho tất cả các thuật toán
        new GenerateMatrices();
        execMatrix = GenerateMatrices.getExecMatrix();
        commMatrix = GenerateMatrices.getCommMatrix();

        // Chạy từng thuật toán
        SchedulerResult fcfsResult = runFCFS();
        SchedulerResult rrResult = runRoundRobin();
        SchedulerResult sjfResult = runSJF();
        SchedulerResult psoResult = runPSO();

        // Phân tích và so sánh kết quả
        if (fcfsResult != null && rrResult != null && sjfResult != null && psoResult != null) {
            ResultAnalyzer analyzer = new ResultAnalyzer();
            
            analyzer.setFCFSResults(fcfsResult.getCloudletList(), fcfsResult.getMakespan());
            analyzer.setRoundRobinResults(rrResult.getCloudletList(), rrResult.getMakespan());
            analyzer.setSJFResults(sjfResult.getCloudletList(), sjfResult.getMakespan());
            analyzer.setPSOResults(psoResult.getCloudletList(), psoResult.getMakespan());
            
            // Hiển thị bảng so sánh và các biểu đồ
            analyzer.displayAllCharts();
            
            Log.printLine("\n" + "=".repeat(80));
            Log.printLine("HOÀN THÀNH SO SÁNH");
            Log.printLine("=".repeat(80));
        } else {
            Log.printLine("Lỗi: Không thể chạy một hoặc nhiều thuật toán!");
        }
    }

    /**
     * Class lưu trữ kết quả của mỗi scheduler
     */
    private static class SchedulerResult {
        private String name;
        private List<Cloudlet> cloudletList;
        private double makespan;

        public SchedulerResult(String name, List<Cloudlet> cloudletList, double makespan) {
            this.name = name;
            this.cloudletList = cloudletList;
            this.makespan = makespan;
        }

        public String getName() {
            return name;
        }

        public List<Cloudlet> getCloudletList() {
            return cloudletList;
        }

        public double getMakespan() {
            return makespan;
        }
    }
}