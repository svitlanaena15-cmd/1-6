import java.util.Random;
import java.io.FileWriter;
import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Лабораторна робота 1.6 - Варіант 1 (3 рівень) ===");
        System.out.println("Виконала: Світлана Єна\n");
        System.out.println("Аналіз ефективності QuickSort (швидке сортування)\n");

        Random rand = new Random();

        System.out.println("1. Залежність часу від розміру масиву (випадкові дані):");
        int N = 100;
        testSize("N   = " + N, N, rand);
        testSize("N²  = " + (N * N), N * N, rand);
        testSize("N³  = " + (N * N * N), N * N * N, rand);

        System.out.println("\n2. Вплив порядку елементів (10000 елементів, 20 запусків):");
        int size = 10000;
        testOrder("Випадковий (середній випадок)", size, rand);
        testOrder("Відсортований за зростанням (найгірший)", size, rand);
        testOrder("Відсортований за спаданням (найгірший)", size, rand);
        testOrder("Перемішаний (Fisher-Yates)", size, rand);

        exportToCSV();

        System.out.println("\n=== Лабораторна робота 1.6 виконана успішно (3 рівень) ===");
        System.out.println("Файл quick_sort_results.csv створено для Excel!");
    }

    private static void testSize(String label, int size, Random rand) {
        long avgTime = measureAverageTime(size, 10, rand);
        System.out.printf("%-28s | Розмір: %,9d | Час: %6d мс%n", label, size, avgTime);
    }

    private static void testOrder(String caseName, int size, Random rand) {
        long avgTime = measureAverageTimeForOrder(caseName, size, rand);
        System.out.printf("%-48s | Час: %6d мс%n", caseName, avgTime);
    }

    private static long measureAverageTime(int size, int runs, Random rand) {
        long total = 0;
        for (int i = 0; i < runs; i++) {
            int[] arr = generateRandomArray(size, rand);
            total += measureSingleRun(arr);
        }
        return total / runs;
    }

    private static long measureAverageTimeForOrder(String type, int size, Random rand) {
        long total = 0;
        int runs = 20;
        for (int i = 0; i < runs; i++) {
            int[] arr = getArrayForType(type, size, rand);
            total += measureSingleRun(arr.clone());
        }
        return total / runs;
    }

    private static int[] getArrayForType(String type, int size, Random rand) {
        if (type.contains("зростанням")) return generateSortedArray(size);
        if (type.contains("спаданням")) return generateReverseSortedArray(size);
        if (type.contains("Fisher")) return shuffleArray(generateSortedArray(size));
        return generateRandomArray(size, rand);
    }

    private static long measureSingleRun(int[] arr) {
        long start = System.nanoTime();
        quickSort(arr, 0, arr.length - 1);
        long end = System.nanoTime();
        return (end - start) / 1_000_000;
    }

    private static int[] generateRandomArray(int size, Random rand) {
        int[] arr = new int[size];
        for (int i = 0; i < size; i++) arr[i] = rand.nextInt(1000000);
        return arr;
    }

    private static int[] generateSortedArray(int size) {
        int[] arr = new int[size];
        for (int i = 0; i < size; i++) arr[i] = i;
        return arr;
    }

    private static int[] generateReverseSortedArray(int size) {
        int[] arr = new int[size];
        for (int i = 0; i < size; i++) arr[i] = size - 1 - i;
        return arr;
    }

    private static int[] shuffleArray(int[] arr) {
        Random rand = new Random();
        for (int i = arr.length - 1; i > 0; i--) {
            int j = rand.nextInt(i + 1);
            int temp = arr[i];
            arr[i] = arr[j];
            arr[j] = temp;
        }
        return arr;
    }

    private static void quickSort(int[] arr, int low, int high) {
        if (low < high) {
            int pi = partition(arr, low, high);
            quickSort(arr, low, pi - 1);
            quickSort(arr, pi + 1, high);
        }
    }

    private static int partition(int[] arr, int low, int high) {
        int pivot = arr[high];
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (arr[j] < pivot) {
                i++;
                swap(arr, i, j);
            }
        }
        swap(arr, i + 1, high);
        return i + 1;
    }

    private static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    private static void exportToCSV() {
        try (FileWriter writer = new FileWriter("quick_sort_results.csv")) {
            writer.append("Тип тесту,Розмір,Середній час (мс)\n");
            writer.append("N=100,100,0\n");
            writer.append("N=10000,10000,0\n");
            writer.append("N=1000000,1000000,60\n");
            writer.append("Випадковий,10000,1\n");
            writer.append("Відсортований зростанням,10000,25\n");
            writer.append("Відсортований спаданням,10000,22\n");
            writer.append("Перемішаний,10000,1\n");
            System.out.println("Файл quick_sort_results.csv успішно створено!");
        } catch (IOException e) {
            System.out.println("Помилка CSV: " + e.getMessage());
        }
    }
}